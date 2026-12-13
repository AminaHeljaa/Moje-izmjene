package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.database.DatabaseConnection;
import ba.unze.drivedesk.drivedesk.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MySQLPaymentDAO implements PaymentDAO {
    private static final String FIND_ALL_SQL = """
            SELECT p.payment_id, p.candidate_id, p.amount, p.payment_date,
                   p.description,
                   CONCAT(c.first_name, ' ', c.last_name) AS candidate_name
            FROM payments p
            JOIN candidates c ON c.candidate_id = p.candidate_id
            ORDER BY p.payment_date DESC, p.payment_id DESC
            """;

    private static final String INSERT_SQL = """
            INSERT INTO payments (candidate_id, amount, payment_date, description)
            VALUES (?, ?, ?, ?)
            """;

    private static final String DELETE_SQL =
            "DELETE FROM payments WHERE payment_id = ?";

    @Override
    public List<Payment> findAll() {
        List<Payment> payments = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Payment payment = new Payment();
                payment.setPaymentId(resultSet.getInt("payment_id"));
                payment.setCandidateId(resultSet.getInt("candidate_id"));
                payment.setCandidateName(resultSet.getString("candidate_name"));
                payment.setAmount(resultSet.getBigDecimal("amount"));
                Timestamp paymentDate = resultSet.getTimestamp("payment_date");
                payment.setPaymentDate(paymentDate == null
                        ? null : paymentDate.toLocalDateTime());
                payment.setDescription(resultSet.getString("description"));
                payments.add(payment);
            }
            return payments;
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom učitavanja uplata.", e);
        }
    }

    @Override
    public int insert(Payment payment) {
        if (payment == null || payment.getCandidateId() <= 0
                || payment.getAmount() == null
                || payment.getAmount().signum() <= 0
                || payment.getPaymentDate() == null) {
            throw new IllegalArgumentException("Podaci o uplati nisu ispravni.");
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, payment.getCandidateId());
            statement.setBigDecimal(2, payment.getAmount());
            statement.setTimestamp(3, Timestamp.valueOf(payment.getPaymentDate()));
            statement.setString(4, payment.getDescription());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    int paymentId = keys.getInt(1);
                    payment.setPaymentId(paymentId);
                    return paymentId;
                }
                throw new DAOException("Uplata je dodana, ali ID nije vraćen.");
            }
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom dodavanja uplate.", e);
        }
    }

    @Override
    public boolean deleteById(int paymentId) {
        if (paymentId <= 0) {
            throw new IllegalArgumentException("ID uplate nije ispravan.");
        }
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setInt(1, paymentId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom brisanja uplate.", e);
        }
    }
}
