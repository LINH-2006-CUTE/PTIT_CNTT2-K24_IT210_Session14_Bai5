package spring_boot.session14_it210_bai5.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import spring_boot.session14_it210_bai5.service.PaymentService;

import java.util.List;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;
    @GetMapping("/checkout")
    public String showCheckout(Model model) {
        model.addAttribute("walletId", 1L);
        model.addAttribute("productIds", List.of(1L, 2L));
        return "paymentCheckout";
    }
    @PostMapping("/process")
    public String processPayment(@RequestParam("walletId") Long walletId,
                                 @RequestParam("productIds") List<Long> productIds,
                                 Model model) {
        try {
            paymentService.processMultiVendorPayment(walletId, productIds);
            model.addAttribute("message", "Thanh toán thành công cho tất cả nhà cung cấp!");
        } catch (Exception e) {
            model.addAttribute("error", "Thanh toán thất bại: " + e.getMessage());
        }
        return "paymentResult";
    }
}