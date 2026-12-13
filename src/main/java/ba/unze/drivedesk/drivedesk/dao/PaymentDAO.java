package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.Payment;

import java.util.List;

public interface PaymentDAO {
    List<Payment> findAll();

    int insert(Payment payment);

    boolean deleteById(int paymentId);
}
