//package in.bushansirgur.cloudshareapi.controller;
//
//import in.bushansirgur.cloudshareapi.document.PaymentTransaction;  // ✅ Keep this
//import in.bushansirgur.cloudshareapi.repository.PaymentTransactionRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.List;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/transactions")
//public class TransactionController {
//
//    private final PaymentTransactionRepository paymentTransactionRepository;
//
//    @GetMapping
//    public ResponseEntity<?> getUserTransactions(Authentication auth) {
//        String clerkId = auth.getName();
//
//        List<PaymentTransaction> transactions = paymentTransactionRepository
//                .findByClerkIdAndStatusOrderByTransactionDateDesc(clerkId, "SUCCESS");
//
//        // ✅ Return empty list if none found
//        return ResponseEntity.ok(transactions.isEmpty() ? List.of() : transactions);
//    }
//}



package in.bushansirgur.cloudshareapi.controller;

import in.bushansirgur.cloudshareapi.document.PaymentTransaction;  // ✅ Keep this
import in.bushansirgur.cloudshareapi.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transactions")
public class TransactionController {

    private final PaymentTransactionRepository paymentTransactionRepository;

    @GetMapping
    public ResponseEntity<?> getUserTransactions(Authentication auth) {
        String clerkId = auth.getName();

        List<PaymentTransaction> transactions = paymentTransactionRepository
                .findByClerkIdAndStatusOrderByTransactionDateDesc(clerkId, "SUCCESS");

        // ✅ Return empty list if none found
        return ResponseEntity.ok(transactions.isEmpty() ? List.of() : transactions);
    }
}
