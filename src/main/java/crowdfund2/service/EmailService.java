package crowdfund2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendVerificationEmail(String to, String token) {

        String link = "http://localhost:8081/api/users/verify?token=" + token;
        System.out.println("VERIFY LINK: " + link);

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo(to);
        mail.setSubject("CrowdFund Account Verification");

        mail.setText(
            "Hello,\n\n" +
            "Welcome to CrowdFund!\n\n" +
            "Please verify your email by clicking the link below:\n\n" +
            link + "\n\n" +
            "This link is valid for 24 hours.\n\n" +
            "Regards,\nCrowdFund Team"
        );

        try {
            mailSender.send(mail);
            System.out.println("MAIL SENT SUCCESS");
        } catch (Exception e) {
            System.out.println("MAIL ERROR:");
            e.printStackTrace();
        }
    }
 // 📁 crowdfund2.service.EmailService

    public void sendContributionThankYou(String to, String name, String campaignTitle, double amount) {

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo(to);
        mail.setSubject("Thank you for your support ❤️");

        mail.setText(
            "Hi " + name + ",\n\n" +
            "Thank you for contributing ₹" + amount + " to \"" + campaignTitle + "\".\n\n" +
            "Your support truly makes a difference.\n\n" +
            "Regards,\nCrowdFund Team"
        );

        try {
            mailSender.send(mail);
            System.out.println("Contributor email sent");
        } catch (Exception e) {
            System.out.println("Contributor email failed");
            e.printStackTrace();
        }
    }
    public void sendOtpEmail(String to, String otp) {

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo(to);
        mail.setSubject("CrowdFund OTP Verification");

        mail.setText(
            "Hello,\n\n" +
            "Your OTP for CrowdFund account verification is:\n\n" +
            otp + "\n\n" +
            "This OTP is valid for 10 minutes.\n\n" +
            "Do not share this OTP with anyone.\n\n" +
            "Regards,\nCrowdFund Team"
        );

        try {
            mailSender.send(mail);
            System.out.println("OTP EMAIL SENT");
        } catch (Exception e) {
            System.out.println("OTP EMAIL FAILED");
            e.printStackTrace();
        }
    }

    public void notifyCampaignOwner(String to, String ownerName, String contributorName, String campaignTitle, double amount) {

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo(to);
        mail.setSubject("You received a contribution 🎉");

        mail.setText(
            "Hi " + ownerName + ",\n\n" +
            "Great news! 🎉\n\n" +
            contributorName + " has contributed ₹" + amount +
            " to your campaign \"" + campaignTitle + "\".\n\n" +
            "Keep going 🚀\n\n" +
            "Regards,\nCrowdFund Team"
        );

        try {
            mailSender.send(mail);
            System.out.println("Owner email sent");
        } catch (Exception e) {
            System.out.println("Owner email failed");
            e.printStackTrace();
        }
    }
}