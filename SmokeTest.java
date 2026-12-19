import controller.AdminController;
import controller.AuthController;
import controller.CustomerController;
import controller.DriverController;
import controller.NotificationController;
import controller.RestaurantController;
import java.util.ArrayList;
import model.Address;
import model.CashOnDelivery;
import model.Customer;
import model.Database;
import model.Delivery;
import model.DeliveryStatus;
import model.MenuItem;
import model.Notification;
import model.Order;
import model.OrderStatus;
import model.PaymentStatus;
import model.Report;
import model.Restaurant;
import model.SimulatedCardPayment;
import model.User;

public class SmokeTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[OK]   " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    public static void main(String[] args) {
        Database.loadSeedData();

        AuthController auth = new AuthController();
        CustomerController cc = new CustomerController(auth);
        RestaurantController rc = new RestaurantController(auth);
        DriverController dc = new DriverController(auth);
        AdminController ac = new AdminController(auth);
        NotificationController nc = new NotificationController(auth);

        // 1. Register & Validation (FR-01)
        check("Register rejects bad email", !auth.register("Ali", "not-an-email", "0100", "1234").equals("OK"));
        check("Register rejects duplicate email", !auth.register("Ali", "customer@ofos.com", "0100", "1234").equals("OK"));
        check("Register valid customer", auth.register("Sara Ali", "sara@ofos.com", "01099999999", "1234").equals("OK"));

        // 2. Login & Logout (FR-02, FR-03)
        check("Login rejects wrong password", !auth.login("customer@ofos.com", "wrong").equals("OK"));
        check("Login succeeds for seed customer", auth.login("customer@ofos.com", "1234").equals("OK"));
        Customer customer = (Customer) auth.getCurrentUser();

        // 3. Profile & Addresses (FR-04, FR-05)
        check("Update profile works", cc.updateProfile("Omar A. Updated", "01088888888").equals("OK"));
        check("Add second address works", cc.addAddress("Work", "20 Smart Village", "Abu Rawash", "Giza", "Bldg 4", false).equals("OK"));

        // 4. Browse & Search Approved Restaurants (FR-06, FR-07, FR-08)
        ArrayList<Restaurant> approved = cc.getApprovedRestaurants();
        check("Only 2 approved restaurants visible initially", approved.size() == 2);
        check("Search by cuisine Italian finds Pizza Corner", cc.searchRestaurants("", "Italian", true).size() == 1);
        Restaurant pizza = approved.get(0);
        Restaurant burger = approved.get(1);

        // 5. Cart Management (FR-10, FR-11, FR-13)
        MenuItem margherita = pizza.getMenuItems().get(0); // 95.0, available
        MenuItem unavailablePizza = pizza.getMenuItems().get(4); // unavailable
        MenuItem beefBurger = burger.getMenuItems().get(0); // different restaurant

        check("Refuse unavailable menu item", !cc.addToCart(pizza, unavailablePizza, 1).equals("OK"));
        check("Add available menu item to cart", cc.addToCart(pizza, margherita, 2).equals("OK"));
        check("Refuse adding item from second restaurant", !cc.addToCart(burger, beefBurger, 1).equals("OK"));
        check("Calculate total = subtotal + 20.0", cc.calculateTotal(customer.getCart()) == (95.0 * 2 + 20.0));

        // 6. Place Order - Simulated Card Failure (FR-12, FR-14, FR-15)
        Address homeAddress = customer.getDefaultAddress();
        int ordersBeforeFail = Database.orders.size();
        String failPayRes = cc.placeOrder(homeAddress, new SimulatedCardPayment(true), "No onions");
        check("Card failure refuses order", !failPayRes.equals("OK"));
        check("Card failure creates no order", Database.orders.size() == ordersBeforeFail);

        // 7. Place Order - Cash on Delivery + Double-Submit Guard + Price Snapshot (FR-12, FR-14, NFR-04)
        String codRes = cc.placeOrder(homeAddress, new CashOnDelivery(), "Ring bell");
        check("Place COD order succeeds", codRes.equals("OK"));
        Order codOrder = cc.getLastCreatedOrder();
        check("COD order starts PENDING", codOrder.getStatus() == OrderStatus.PENDING);
        check("COD payment starts PENDING", codOrder.getPayment().getStatus() == PaymentStatus.PENDING);
        check("Cart cleared immediately after placing order", customer.getCart().isEmpty());
        check("Double submit blocked by empty cart", !cc.placeOrder(homeAddress, new CashOnDelivery(), "").equals("OK"));
        check("Delete address used by active order is refused", !cc.deleteAddress(homeAddress.getId()).equals("OK"));

        // Verify OrderItem snapshot is unaffected if menu price later changes
        double snapshotPrice = codOrder.getItems().get(0).getUnitPrice();
        margherita.setPrice(999.0);
        check("OrderItem keeps original price snapshot", codOrder.getItems().get(0).getUnitPrice() == snapshotPrice);
        margherita.setPrice(95.0);

        // 8. Place second order (Card Success) and test Cancel while PENDING (FR-18)
        cc.addToCart(pizza, margherita, 1);
        check("Place Card Success order", cc.placeOrder(homeAddress, new SimulatedCardPayment(false), "").equals("OK"));
        Order cardOrder = cc.getLastCreatedOrder();
        check("Card payment is PAID immediately", cardOrder.getPayment().getStatus() == PaymentStatus.PAID);
        check("Cancel PENDING order succeeds", cc.cancelOrder(cardOrder.getId()).equals("OK"));
        check("Cancelled order status is CANCELLED", cardOrder.getStatus() == OrderStatus.CANCELLED);

        // 9. Role Checks while logged in as Customer (NFR-02)
        check("Customer cannot call Admin approveRestaurant", !ac.approveRestaurant(3).equals("OK"));
        check("Customer cannot call Staff acceptOrder", !rc.acceptOrder(codOrder.getId()).equals("OK"));
        check("Customer cannot call Driver markPickedUp", !dc.markPickedUp(1).equals("OK"));

        // Cross-customer ownership check
        auth.logout();
        auth.login("sara@ofos.com", "1234");
        check("Other customer cannot cancel Omar's order", !cc.cancelOrder(codOrder.getId()).equals("OK"));
        check("Other customer cannot track Omar's order", cc.trackOrder(codOrder.getId()).contains("denied") || cc.trackOrder(codOrder.getId()).contains("not found"));

        // 10. Restaurant Staff Flow (FR-09, FR-19, FR-20, FR-21)
        auth.logout();
        auth.login("burger@ofos.com", "1234");
        check("Burger staff cannot see Pizza Corner orders", rc.getIncomingOrders().isEmpty());
        check("Burger staff cannot accept Pizza Corner order", !rc.acceptOrder(codOrder.getId()).equals("OK"));

        auth.logout();
        auth.login("pizza@ofos.com", "1234");
        check("Menu rejects negative price", !rc.addMenuItem("Bad Item", "", "Sides", -5.0, true).equals("OK"));
        check("Menu rejects empty name", !rc.addMenuItem("  ", "", "Sides", 50.0, true).equals("OK"));
        check("Menu adds valid item", rc.addMenuItem("Calzone", "Folded pizza", "Pizza", 120.0, true).equals("OK"));

        check("Pizza staff sees incoming order", rc.getIncomingOrders().size() >= 1);
        check("Invalid transition PENDING -> PREPARING refused", !rc.updatePreparation(codOrder.getId(), OrderStatus.PREPARING).equals("OK"));
        check("Reject without reason refused", !rc.rejectOrder(codOrder.getId(), "   ").equals("OK"));
        check("Accept PENDING order succeeds", rc.acceptOrder(codOrder.getId()).equals("OK"));
        check("Update ACCEPTED -> PREPARING succeeds", rc.updatePreparation(codOrder.getId(), OrderStatus.PREPARING).equals("OK"));

        // Customer cannot cancel once PREPARING
        auth.logout();
        auth.login("customer@ofos.com", "1234");
        check("Cancel PREPARING order refused", !cc.cancelOrder(codOrder.getId()).equals("OK"));

        // Staff marks READY_FOR_PICKUP -> auto assigns first active driver
        auth.logout();
        auth.login("pizza@ofos.com", "1234");
        check("Update PREPARING -> READY_FOR_PICKUP creates delivery", rc.updatePreparation(codOrder.getId(), OrderStatus.READY_FOR_PICKUP).equals("OK"));
        Delivery delivery = codOrder.getDelivery();
        check("Delivery created with ASSIGNED status", delivery != null && delivery.getStatus() == DeliveryStatus.ASSIGNED);
        check("First active driver assigned (driver1)", delivery.getDriver().getEmail().equals("driver1@ofos.com"));

        // 11. Driver Flow + Ownership Checks (FR-22, FR-23)
        auth.logout();
        auth.login("driver2@ofos.com", "1234");
        check("Driver 2 sees 0 assigned deliveries", dc.getAssignedDeliveries().isEmpty());
        check("Driver 2 cannot pick up Driver 1's delivery", !dc.markPickedUp(delivery.getId()).equals("OK"));

        auth.logout();
        auth.login("driver1@ofos.com", "1234");
        check("Driver 1 sees 1 assigned delivery", dc.getAssignedDeliveries().size() == 1);
        check("Cannot mark delivered before pickup", !dc.markDelivered(delivery.getId()).equals("OK"));
        check("Driver 1 marks delivery PICKED_UP", dc.markPickedUp(delivery.getId()).equals("OK"));
        check("Order status updated to PICKED_UP", codOrder.getStatus() == OrderStatus.PICKED_UP);
        check("Driver 1 marks delivery DELIVERED", dc.markDelivered(delivery.getId()).equals("OK"));
        check("Order status updated to DELIVERED", codOrder.getStatus() == OrderStatus.DELIVERED);
        check("COD payment automatically marked PAID on delivery", codOrder.getPayment().getStatus() == PaymentStatus.PAID);
        check("Invalid transition DELIVERED -> PICKED_UP refused", !codOrder.changeStatus(OrderStatus.PICKED_UP));

        // 12. Customer Review, Report, Notifications (FR-24, FR-25, FR-26)
        auth.logout();
        auth.login("customer@ofos.com", "1234");
        check("Submit review on delivered order succeeds", cc.submitReview(codOrder.getId(), 5, "Hot and fresh!").equals("OK"));
        check("Duplicate review on same order refused", !cc.submitReview(codOrder.getId(), 4, "Again").equals("OK"));
        check("Restaurant average rating updated to 5.0", pizza.getAverageRating() == 5.0);
        check("Report problem requires reason", !cc.reportProblem(codOrder, pizza, "", "Missing napkin").equals("OK"));
        check("Report problem succeeds", cc.reportProblem(codOrder, pizza, "Other", "Slightly late").equals("OK"));

        ArrayList<Notification> notifs = nc.getNotifications(customer);
        check("Customer received notifications", notifs.size() >= 4);
        check("Mark all notifications read", nc.markAllAsRead(customer).equals("OK"));

        // 13. Admin Flow (FR-27, FR-28, FR-29, FR-30)
        auth.logout();
        auth.login("admin@ofos.com", "admin123");
        check("Admin sees 1 pending restaurant", ac.getPendingRestaurants().size() == 1);
        Restaurant pendingRest = ac.getPendingRestaurants().get(0);
        check("Admin approves pending restaurant", ac.approveRestaurant(pendingRest.getId()).equals("OK"));
        check("Approved restaurants count is now 3", cc.getApprovedRestaurants().size() == 3);

        Report report = ac.getReports().get(0);
        check("Admin resolves customer report", ac.resolveReport(report.getId()).equals("OK"));
        check("Report status is RESOLVED", "RESOLVED".equals(report.getStatus()));

        User sara = Database.findUserByEmail("sara@ofos.com");
        check("Admin suspends user", ac.suspendUser(sara.getId()).equals("OK"));
        check("Admin views activity log", ac.getActivityLog().size() > 5);

        auth.logout();
        check("Suspended user refused login", !auth.login("sara@ofos.com", "1234").equals("OK"));

        // Reactivate user
        auth.login("admin@ofos.com", "admin123");
        check("Admin reactivates user", ac.reactivateUser(sara.getId()).equals("OK"));
        auth.logout();
        check("Reactivated user can log in again", auth.login("sara@ofos.com", "1234").equals("OK"));

        System.out.println("\n=== SmokeTest Summary: " + passed + " passed, " + failed + " failed ===");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
