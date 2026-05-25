//package in.bushansirgur.cloudshareapi.service;
//
//import com.fasterxml.jackson.databind.util.JSONPObject;
//import com.razorpay.Order;
//import com.razorpay.RazorpayClient;
//import in.bushansirgur.cloudshareapi.document.PaymentTransaction;
//import in.bushansirgur.cloudshareapi.document.ProfileDocument;
//import in.bushansirgur.cloudshareapi.dto.PaymentDTO;
//import in.bushansirgur.cloudshareapi.dto.PaymentVerificationDTO;
//import in.bushansirgur.cloudshareapi.repository.PaymentTransactionRepository;
//import lombok.RequiredArgsConstructor;
//import org.json.JSONObject;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import javax.crypto.Mac;
//import javax.crypto.spec.SecretKeySpec;
//import java.security.InvalidKeyException;
//import java.security.NoSuchAlgorithmException;
//import java.time.LocalDateTime;
//import java.util.Formatter;
//
//@Service
//@RequiredArgsConstructor
//public class PaymentService {
//
//    private final ProfileService profileService;
//    private final UserCreditsService userCreditsService;
//    private final PaymentTransactionRepository paymentTransactionRepository;
//
//    @Value("${razorpay.key.id}")
//    private String razorpayKeyId;
//    @Value("${razorpay.key.secret}")
//    private String razorpayKeySecret;
//
//    public PaymentDTO createOrder(PaymentDTO paymentDTO) {
//        try {
//            ProfileDocument currentProfile = profileService.getCurrentProfile();
//            String clerkId = currentProfile.getClerkId();
//            RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
//
//            JSONObject orderRequest = new JSONObject();
//            orderRequest.put("amount", paymentDTO.getAmount());
//            orderRequest.put("currency", paymentDTO.getCurrency());
//            orderRequest.put("receipt", "order_"+System.currentTimeMillis());
//
//            Order order = razorpayClient.orders.create(orderRequest);
//            String orderId = order.get("id");
//
//            //create pending transaction record
//            PaymentTransaction transaction = PaymentTransaction.builder()
//                    .clerkId(clerkId)
//                    .orderId(orderId)
//                    .planId(paymentDTO.getPlanId())
//                    .amount(paymentDTO.getAmount())
//                    .currency(paymentDTO.getCurrency())
//                    .status("PENDING")
//                    .transactionDate(LocalDateTime.now())
//                    .userEmail(currentProfile.getEmail())
//                    .userName(currentProfile.getFirstName()+" "+currentProfile.getLastName())
//                    .build();
//
//            paymentTransactionRepository.save(transaction);
//
//            return PaymentDTO.builder()
//                    .orderId(orderId)
//                    .success(true)
//                    .message("Order created successfully")
//                    .build();
//
//        }catch (Exception e) {
//            return PaymentDTO.builder()
//                    .success(false)
//                    .message("Error creating order: "+e.getMessage())
//                    .build();
//        }
//    }
//
//    public PaymentDTO verifyPayment(PaymentVerificationDTO request) {
//        try {
//            ProfileDocument currentProfile = profileService.getCurrentProfile();
//            String clerkId = currentProfile.getClerkId();
//
//            String data = request.getRazorpay_order_id()+ "|" +request.getRazorpay_payment_id();
//            String generatedSignature = generateHmacSha256Signature(data, razorpayKeySecret);
//            if (!generatedSignature.equals(request.getRazorpay_signature())) {
//                updateTransactionStatus(request.getRazorpay_order_id(), "FAILED", request.getRazorpay_payment_id(), null);
//                return PaymentDTO.builder()
//                        .success(false)
//                        .message("Payment signature verification failed")
//                        .build();
//            }
//
//            //Add credits based on plan
//            int creditsToAdd = 0;
//            String plan = "BASIC";
//
//            switch (request.getPlanId()) {
//                case "premium":
//                    creditsToAdd = 500;
//                    plan = "PREMIUM";
//                    break;
//                case "ultimate":
//                    creditsToAdd = 5000;
//                    plan = "ULTIMATE";
//                    break;
//            }
//
//            if (creditsToAdd > 0) {
//                userCreditsService.addCredits(clerkId, creditsToAdd, plan);
//                updateTransactionStatus(request.getRazorpay_order_id(), "SUCCESS", request.getRazorpay_payment_id(), creditsToAdd);
//                return PaymentDTO.builder()
//                        .success(true)
//                        .message("Payment verified and credits added successfully")
//                        .credits(userCreditsService.getUserCredits(clerkId).getCredits())
//                        .build();
//            } else {
//                updateTransactionStatus(request.getRazorpay_order_id(), "FAILED", request.getRazorpay_payment_id(), null);
//                return PaymentDTO.builder()
//                        .success(false)
//                        .message("Invalid plan selected")
//                        .build();
//            }
//        }catch (Exception e) {
//            try {
//                updateTransactionStatus(request.getRazorpay_order_id(), "ERROR", request.getRazorpay_payment_id(), null);
//            } catch (Exception ex) {
//                throw new RuntimeException(ex);
//            }
//            return PaymentDTO.builder()
//                    .success(false)
//                    .message("Error verifying payment:"+e.getMessage())
//                    .build();
//        }
//    }
//
//    private void updateTransactionStatus(String razorpayOrderId, String status, String razorpayPaymentId, Integer creditsToAdd) {
//        paymentTransactionRepository.findAll().stream()
//                .filter(t -> t.getOrderId() != null && t.getOrderId().equals(razorpayOrderId))
//                .findFirst()
//                .map(transaction -> {
//                    transaction.setStatus(status);
//                    transaction.setPaymentId(razorpayPaymentId);
//                    if (creditsToAdd != null) {
//                        transaction.setCreditsAdded(creditsToAdd);
//                    }
//                    return paymentTransactionRepository.save(transaction);
//                })
//                .orElse(null);
//    }
//
//    /**
//     * Generate HMAC SHA256 signature for payment verification
//     */
//    private String generateHmacSha256Signature(String data, String secret)
//            throws NoSuchAlgorithmException, InvalidKeyException {
//        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
//        Mac mac = Mac.getInstance("HmacSHA256");
//        mac.init(secretKey);
//
//        byte[] hmacData = mac.doFinal(data.getBytes());
//
//        return toHexString(hmacData);
//    }
//
//    private String toHexString(byte[] bytes) {
//        Formatter formatter = new Formatter();
//        for (byte b : bytes) {
//            formatter.format("%02x", b);
//        }
//        String result = formatter.toString();
//        formatter.close();
//        return result;
//    }
//}






package in.bushansirgur.cloudshareapi.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import in.bushansirgur.cloudshareapi.document.PaymentTransaction;
import in.bushansirgur.cloudshareapi.document.ProfileDocument;
import in.bushansirgur.cloudshareapi.dto.PaymentDTO;
import in.bushansirgur.cloudshareapi.dto.PaymentVerificationDTO;
import in.bushansirgur.cloudshareapi.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Formatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final ProfileService profileService;
    private final UserCreditsService userCreditsService;
    private final PaymentTransactionRepository paymentTransactionRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;
    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    // ORIGINAL: Creates NEW order only
    public PaymentDTO createOrder(PaymentDTO paymentDTO) {
        try {
            ProfileDocument currentProfile = profileService.getCurrentProfile();
            String clerkId = currentProfile.getClerkId();
            RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", paymentDTO.getAmount());
            orderRequest.put("currency", paymentDTO.getCurrency());
            orderRequest.put("receipt", "order_" + System.currentTimeMillis());

            Order order = razorpayClient.orders.create(orderRequest);
            String orderId = order.get("id");

            // Create pending transaction record
            PaymentTransaction transaction = PaymentTransaction.builder()
                    .clerkId(clerkId)
                    .orderId(orderId)
                    .planId(paymentDTO.getPlanId())
                    .amount(paymentDTO.getAmount())
                    .currency(paymentDTO.getCurrency())
                    .status("PENDING")
                    .transactionDate(LocalDateTime.now())
                    .userEmail(currentProfile.getEmail())
                    .userName(currentProfile.getFirstName() + " " + currentProfile.getLastName())
                    .retryCount(0)  // NEW: Track retries
                    .build();

            paymentTransactionRepository.save(transaction);

            log.info("Created new order: {} for user: {}", orderId, clerkId);
            return PaymentDTO.builder()
                    .orderId(orderId)
                    .success(true)
                    .message("Order created successfully")
                    .build();

        } catch (Exception e) {
            log.error("Order creation failed: {}", e.getMessage());
            return PaymentDTO.builder()
                    .success(false)
                    .message("Error creating order: " + e.getMessage())
                    .build();
        }
    }

    // NEW: CRITICAL BUG FIX - Retry existing order (THIS SOLVES YOUR ISSUE)
    public PaymentDTO getExistingOrder(String razorpayOrderId) {
        PaymentDTO dto = PaymentDTO.builder().build();

        try {
            RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            // 1. Verify order exists in Razorpay and is retryable
            Order order = razorpayClient.orders.fetch(razorpayOrderId);
            if (!"created".equals(order.get("status"))) {
                dto.setSuccess(false);
                dto.setMessage("Order already processed or expired");
                return dto;
            }

            // 2. Find transaction in your DB
            Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository
                    .findByOrderId(razorpayOrderId);

            if (transactionOpt.isEmpty()) {
                dto.setSuccess(false);
                dto.setMessage("Transaction not found for order");
                return dto;
            }

            PaymentTransaction transaction = transactionOpt.get();
            if (transaction.getRetryCount() >= 3) {
                dto.setSuccess(false);
                dto.setMessage("Max retry attempts exceeded");
                return dto;
            }

            // 3. Increment retry count
            transaction.setRetryCount(transaction.getRetryCount() + 1);
            transaction.setStatus("RETRY_PENDING");
            paymentTransactionRepository.save(transaction);

            log.info("Order {} retrieved for retry #{} for user {}",
                    razorpayOrderId, transaction.getRetryCount(), transaction.getClerkId());

            dto.setSuccess(true);
            dto.setOrderId(razorpayOrderId);
            dto.setAmount(transaction.getAmount());
            dto.setMessage("Order ready for retry - attempt " + transaction.getRetryCount());
            return dto;

        } catch (RazorpayException e) {
            log.error("Razorpay error for order {}: {}", razorpayOrderId, e.getMessage());
            dto.setSuccess(false);
            dto.setMessage("Invalid order: " + e.getMessage());
            return dto;
        } catch (Exception e) {
            log.error("Error fetching order {}: {}", razorpayOrderId, e.getMessage());
            dto.setSuccess(false);
            dto.setMessage("Server error: " + e.getMessage());
            return dto;
        }
    }

    // ORIGINAL: Payment verification
    public PaymentDTO verifyPayment(PaymentVerificationDTO request) {
        try {
            ProfileDocument currentProfile = profileService.getCurrentProfile();
            String clerkId = currentProfile.getClerkId();

            String data = request.getRazorpay_order_id() + "|" + request.getRazorpay_payment_id();
            String generatedSignature = generateHmacSha256Signature(data, razorpayKeySecret);

            if (!generatedSignature.equals(request.getRazorpay_signature())) {
                updateTransactionStatus(request.getRazorpay_order_id(), "FAILED",
                        request.getRazorpay_payment_id(), null);
                return PaymentDTO.builder()
                        .success(false)
                        .message("Payment signature verification failed")
                        .build();
            }

            // Add credits based on plan
            int creditsToAdd = 0;
            String plan = "BASIC";

            switch (request.getPlanId()) {
                case "premium":
                    creditsToAdd = 500;
                    plan = "PREMIUM";
                    break;
                case "ultimate":
                    creditsToAdd = 5000;
                    plan = "ULTIMATE";
                    break;
            }

            if (creditsToAdd > 0) {
                userCreditsService.addCredits(clerkId, creditsToAdd, plan);
                updateTransactionStatus(request.getRazorpay_order_id(), "SUCCESS",
                        request.getRazorpay_payment_id(), creditsToAdd);
                return PaymentDTO.builder()
                        .success(true)
                        .message("Payment verified and credits added successfully")
                        .credits(userCreditsService.getUserCredits(clerkId).getCredits())
                        .build();
            } else {
                updateTransactionStatus(request.getRazorpay_order_id(), "FAILED",
                        request.getRazorpay_payment_id(), null);
                return PaymentDTO.builder()
                        .success(false)
                        .message("Invalid plan selected")
                        .build();
            }
        } catch (Exception e) {
            log.error("Payment verification failed: {}", e.getMessage());
            try {
                updateTransactionStatus(request.getRazorpay_order_id(), "ERROR",
                        request.getRazorpay_payment_id(), null);
            } catch (Exception ex) {
                log.error("Failed to update transaction status", ex);
            }
            return PaymentDTO.builder()
                    .success(false)
                    .message("Error verifying payment: " + e.getMessage())
                    .build();
        }
    }

    // NEW: Webhook handler for payment.failed events
    public void handleWebhook(String payload, String signature) {
        try {
            JSONObject event = new JSONObject(payload);
            String eventName = event.get("event").toString();

            if ("payment.failed".equals(eventName)) {
                JSONObject data = event.getJSONArray("data").getJSONObject(0);
                String orderId = data.getJSONObject("order").getString("entity_id");
                String paymentId = data.getString("id");
                String errorCode = data.getJSONObject("error").getString("code");

                // Update transaction for retry
                Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByOrderId(orderId);
                transactionOpt.ifPresent(transaction -> {
                    transaction.setStatus("FAILED_RETRYABLE");
                    transaction.setPaymentId(paymentId);
                    transaction.setErrorCode(errorCode);
                    paymentTransactionRepository.save(transaction);
                    log.info("Webhook marked order {} as retryable. Error: {}", orderId, errorCode);
                });
            }
        } catch (Exception e) {
            log.error("Webhook processing failed: {}", e.getMessage());
        }
    }

    // NEW: Get order status for frontend
    public PaymentDTO getOrderStatus(String orderId) {
        PaymentDTO dto = PaymentDTO.builder().build();
        try {
            Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByOrderId(orderId);
            if (transactionOpt.isPresent()) {
                PaymentTransaction transaction = transactionOpt.get();
                dto.setSuccess(true);
                dto.setOrderId(orderId);
                dto.setStatus(transaction.getStatus());
                dto.setMessage("Status: " + transaction.getStatus());
                return dto;
            }
            dto.setSuccess(false);
            dto.setMessage("Order not found");
            return dto;
        } catch (Exception e) {
            log.error("Error checking order status: {}", e.getMessage());
            dto.setSuccess(false);
            dto.setMessage("Error checking status");
            return dto;
        }
    }

    // OPTIMIZED: Use repository findByOrderId instead of findAll()
    private void updateTransactionStatus(String razorpayOrderId, String status, String razorpayPaymentId, Integer creditsToAdd) {
        Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByOrderId(razorpayOrderId);
        transactionOpt.ifPresent(transaction -> {
            transaction.setStatus(status);
            transaction.setPaymentId(razorpayPaymentId);
            if (creditsToAdd != null) {
                transaction.setCreditsAdded(creditsToAdd);
            }
            paymentTransactionRepository.save(transaction);
            log.info("Updated transaction {} to status: {}", razorpayOrderId, status);
        });
    }

    private String generateHmacSha256Signature(String data, String secret)
            throws NoSuchAlgorithmException, InvalidKeyException {
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(secretKey);
        byte[] hmacData = mac.doFinal(data.getBytes());
        return toHexString(hmacData);
    }

    private String toHexString(byte[] bytes) {
        Formatter formatter = new Formatter();
        for (byte b : bytes) {
            formatter.format("%02x", b);
        }
        String result = formatter.toString();
        formatter.close();
        return result;
    }
}
