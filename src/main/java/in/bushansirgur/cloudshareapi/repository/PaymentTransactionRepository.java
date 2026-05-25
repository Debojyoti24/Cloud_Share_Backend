//package in.bushansirgur.cloudshareapi.repository;
//
//import in.bushansirgur.cloudshareapi.document.PaymentTransaction;
//import org.springframework.data.mongodb.repository.MongoRepository;
//
//import java.util.List;
//
//public interface PaymentTransactionRepository extends MongoRepository<PaymentTransaction, String> {
//
//    List<PaymentTransaction> findByClerkId(String clerkId);
//
//    List<PaymentTransaction> findByClerkIdOrderByTransactionDateDesc(String clerkId);
//
//    List<PaymentTransaction> findByClerkIdAndStatusOrderByTransactionDateDesc(String clerkId, String status);
//}


package in.bushansirgur.cloudshareapi.repository;

import in.bushansirgur.cloudshareapi.document.PaymentTransaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends MongoRepository<PaymentTransaction, String> {

    List<PaymentTransaction> findByClerkId(String clerkId);

    List<PaymentTransaction> findByClerkIdOrderByTransactionDateDesc(String clerkId);

    List<PaymentTransaction> findByClerkIdAndStatusOrderByTransactionDateDesc(String clerkId, String status);

    // ✅ ADD THIS SINGLE LINE - FIXES ALL COMPILATION ERRORS
    Optional<PaymentTransaction> findByOrderId(String orderId);
}
