package spring_boot.session14_it210_bai5.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import spring_boot.session14_it210_bai5.model.Product;
import spring_boot.session14_it210_bai5.model.Vendor;
import spring_boot.session14_it210_bai5.model.Wallet;

import java.util.List;

@Service
public class PaymentService {
    @Autowired
    private SessionFactory sessionFactory;

    public void processMultiVendorPayment(Long walletId, List<Long> productIds) {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        try {
            Wallet wallet = session.find(Wallet.class, walletId);
            double totalBill = 0;

            for (Long pId : productIds) {
                Product p = session.find(Product.class, pId);
                if (p.getStock() <= 0) throw new Exception("Sản phẩm " + p.getName() + " hết hàng!");

                totalBill += p.getPrice();
                p.setStock(p.getStock() - 1);
                session.merge(p);

                Vendor v = session.find(Vendor.class, p.getVendorId());
                v.setTotalRevenue(v.getTotalRevenue() + p.getPrice());
                session.merge(v);
            }

            if (wallet.getBalance() < totalBill) throw new Exception("Ví không đủ tiền!");

            wallet.setBalance(wallet.getBalance() - totalBill);
            session.merge(wallet);

            tx.commit();
            System.out.println("thanh toan thnah cong");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("thanh toan that bai: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}