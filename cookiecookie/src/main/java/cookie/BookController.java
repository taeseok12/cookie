package cookie;

import java.net.URLEncoder;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping("bookList")
    public String bookList(Model model) {
        List<Book> books = bookService.getAllBooks();
        model.addAttribute("books", books);
        return "bookList";
    }

    @PostMapping("addToCart")
    public String addToCart(
            @RequestParam("bookId") String bookId,
            @RequestParam("bookName") String bookName,
            @RequestParam("price") String price,
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        String encodedId = URLEncoder.encode(bookId, StandardCharsets.UTF_8.toString());
        String encodedName = URLEncoder.encode(bookName, StandardCharsets.UTF_8.toString());
        String encodedPrice = URLEncoder.encode(price, StandardCharsets.UTF_8.toString());

        Cookie[] cookies = request.getCookies();
        String cartValue = "";

        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("cart".equals(c.getName())) {
                    cartValue = c.getValue();
                }
            }
        }

        List<String> items = new ArrayList<>();
        boolean found = false;

        if (!cartValue.isEmpty()) {
            String[] splitItems = cartValue.split("\\|");
            for (String item : splitItems) {
                String[] parts = item.split(":");
                if (parts.length == 4) {
                    String currentId = URLDecoder.decode(parts[0], StandardCharsets.UTF_8.toString());
                    String currentName = parts[1];
                    String currentPrice = parts[2];
                    int currentQty = Integer.parseInt(parts[3]);

                    if (currentId.equals(bookId)) {
                        currentQty++;
                        found = true;
                    }

                    String newItem = URLEncoder.encode(currentId, StandardCharsets.UTF_8.toString()) + ":"
                            + parts[1] + ":" + parts[2] + ":" + currentQty;
                    items.add(newItem);
                } else {
                    items.add(item);
                }
            }
        }

        if (!found) {
            String newItem = encodedId + ":" + encodedName + ":" + encodedPrice + ":1";
            items.add(newItem);
        }

        String newCartValue = String.join("|", items);

        Cookie cartCookie = new Cookie("cart", newCartValue);
        cartCookie.setMaxAge(60 * 60 * 24);
        cartCookie.setPath("/");
        response.addCookie(cartCookie);

        return "redirect:/cookie/bookList";
    }

    @GetMapping("cart")
    public String viewCart(HttpServletRequest request, Model model) throws Exception {
        Cookie[] cookies = request.getCookies();
        List<Book> cartItems = new ArrayList<>();

        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("cart".equals(c.getName())) {
                    String[] items = c.getValue().split("\\|");
                    for (String item : items) {
                        String[] parts = item.split(":");
                        if (parts.length == 4) {
                            String decodedId = URLDecoder.decode(parts[0], StandardCharsets.UTF_8.toString());
                            String decodedName = URLDecoder.decode(parts[1], StandardCharsets.UTF_8.toString());
                            String decodedPrice = URLDecoder.decode(parts[2], StandardCharsets.UTF_8.toString());
                            int quantity = Integer.parseInt(parts[3]);
                            Book book = new Book(decodedId, decodedName, decodedPrice, quantity);
                            cartItems.add(book);
                        }
                    }
                }
            }
        }
        model.addAttribute("cartItems", cartItems);
        return "cart";
    }

    @PostMapping("cart/clear")
    public String clearCart(HttpServletResponse response) {
        Cookie cookie = new Cookie("cart", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return "redirect:/cookie/cart";
    }

    @PostMapping("cart/remove")
    public String removeItem(
            @RequestParam("bookId") String bookId,
            @CookieValue(value = "cart", defaultValue = "") String cart,
            HttpServletResponse response) throws Exception {

        if (!cart.isEmpty()) {
            String[] items = cart.split("\\|");
            StringBuilder updatedCart = new StringBuilder();

            for (String item : items) {
                String[] parts = item.split(":");

                if (parts.length != 4) {
                    continue;
                }

                String decodedId = URLDecoder.decode(parts[0], StandardCharsets.UTF_8.toString());
                String decodedName = URLDecoder.decode(parts[1], StandardCharsets.UTF_8.toString());
                String decodedPrice = URLDecoder.decode(parts[2], StandardCharsets.UTF_8.toString());
                int quantity;
                try {
                    quantity = Integer.parseInt(parts[3]);
                } catch (NumberFormatException e) {
                    quantity = 1;
                }

                if (decodedId.equals(bookId)) {
                    quantity -= 1;
                    System.out.println("감소 후 수량: " + quantity);
                }

                if (quantity > 0) {
                    String encId = URLEncoder.encode(decodedId, StandardCharsets.UTF_8.toString());
                    String encName = URLEncoder.encode(decodedName, StandardCharsets.UTF_8.toString());
                    String encPrice = URLEncoder.encode(decodedPrice, StandardCharsets.UTF_8.toString());
                    String encQty = URLEncoder.encode(String.valueOf(quantity), StandardCharsets.UTF_8.toString());

                    if (updatedCart.length() > 0) {
                        updatedCart.append("|");
                    }
                    updatedCart.append(encId).append(":").append(encName).append(":").append(encPrice).append(":").append(encQty);
                } else {
                    System.out.println("삭제됨: " + decodedId + ":" + decodedName + ":" + decodedPrice);
                }
            }

            Cookie newCart = new Cookie("cart", updatedCart.toString());
            newCart.setPath("/");
            newCart.setMaxAge(60 * 60 * 24);
            response.addCookie(newCart);
        }

        return "redirect:/cookie/cart";
    }

}
