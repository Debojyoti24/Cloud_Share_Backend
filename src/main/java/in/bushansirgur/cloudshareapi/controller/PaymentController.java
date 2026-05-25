//package in.bushansirgur.cloudshareapi.controller;
//
//import in.bushansirgur.cloudshareapi.dto.PaymentDTO;
//import in.bushansirgur.cloudshareapi.dto.PaymentVerificationDTO;
//import in.bushansirgur.cloudshareapi.service.PaymentService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/payments")
//public class PaymentController {
//
//    private final PaymentService paymentService;
//
//    @PostMapping("/create-order")
//    public ResponseEntity<?> createOrder(@RequestBody PaymentDTO paymentDTO) {
//        PaymentDTO response = paymentService.createOrder(paymentDTO);
//
//        if (response.getSuccess()) {
//            return ResponseEntity.ok(response);
//        } else {
//            return ResponseEntity.badRequest().body(response);
//        }
//    }
//
//    @PostMapping("/verify-payment")
//    public ResponseEntity<?> verifyPayment(@RequestBody PaymentVerificationDTO request) {
//       PaymentDTO response = paymentService.verifyPayment(request);
//        if (response.getSuccess()) {
//            return ResponseEntity.ok(response);
//        } else {
//            return ResponseEntity.badRequest().body(response);
//        }
//    }
//}




package in.bushansirgur.cloudshareapi.controller;

import in.bushansirgur.cloudshareapi.dto.PaymentDTO;
import in.bushansirgur.cloudshareapi.dto.PaymentVerificationDTO;
import in.bushansirgur.cloudshareapi.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    // ORIGINAL: Creates NEW order only
    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody PaymentDTO paymentDTO) {
        PaymentDTO response = paymentService.createOrder(paymentDTO);
        return response.getSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    // NEW: Retry with EXISTING order_id (CRITICAL BUG FIX)
    @PostMapping("/retry-order")
    public ResponseEntity<?> retryOrder(@RequestBody Map<String, String> request) {
        String orderId = request.get("order_id");
        PaymentDTO response = paymentService.getExistingOrder(orderId);
        return response.getSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    // ORIGINAL: Payment verification
    @PostMapping("/verify-payment")
    public ResponseEntity<?> verifyPayment(@RequestBody PaymentVerificationDTO request) {
        PaymentDTO response = paymentService.verifyPayment(request);
        return response.getSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    // NEW: Razorpay Webhook Handler (CRITICAL BUG FIX)
    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature
    ) {
        paymentService.handleWebhook(payload, signature);
        return ResponseEntity.ok("Webhook received");
    }

    // NEW: Check payment status for UI (helps retry button state)
    @GetMapping("/order-status/{orderId}")
    public ResponseEntity<?> getOrderStatus(@PathVariable String orderId) {
        PaymentDTO response = paymentService.getOrderStatus(orderId);
        return response.getSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }
}
