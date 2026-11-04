package org.psframework.utils;

// Imports
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Properties;

public final class PSSMTP {
    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String from;
    private final Session session;

    /**
     * Creates a new SMTP config.
     * @param host The SMTP's host.
     * @param port The SMTP's port.
     * @param username The SMTP's username.
     * @param password The SMTP's password.
     * @param from The source.
     * @param startTls Should use TLS.
     * @param ssl Should use SSL.
     */
    public PSSMTP(String host, int port, String username, String password, String from, boolean startTls, boolean ssl) {
        if (host == null || host.isBlank())
            throw new IllegalArgumentException("SMTP host cannot be empty");

        if (port < 1 || port > 65535)
            throw new IllegalArgumentException("Invalid SMTP port");

        if (from == null || from.isBlank())
            throw new IllegalArgumentException("Sender address cannot be empty");

        if (startTls && ssl)
            throw new IllegalArgumentException("STARTTLS and SSL cannot both be enabled");

        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.from = from;

        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", String.valueOf(port));
        properties.put("mail.smtp.auth", String.valueOf(username != null && !username.isBlank()));
        properties.put("mail.smtp.starttls.enable", String.valueOf(startTls));
        properties.put("mail.smtp.starttls.required", String.valueOf(startTls));
        properties.put("mail.smtp.ssl.enable", String.valueOf(ssl));
        properties.put("mail.smtp.ssl.checkserveridentity", "true");
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");
        this.session = Session.getInstance(properties);
    }

    /**
     * Sends an email.
     */
    public void send(String recipient, String subject, String content) throws MessagingException {
        this.send(List.of(recipient), subject, content, false);
    }

    /**
     * Sends an email.
     */
    public void sendHtml(String recipient, String subject, String content) throws MessagingException {
        this.send(List.of(recipient), subject, content, true);
    }

    /**
     * Sends an email to multiple recipients.
     * @param recipients The recipients.
     * @param subject The subject.
     * @param content The content.
     * @param isHtml is html.
     */
    public void send(List<String> recipients, String subject, String content, boolean isHtml) throws MessagingException {
        if (recipients == null || recipients.isEmpty())
            throw new IllegalArgumentException("At least one recipient is required.");

        if ((this.username != null && !this.username.isBlank()) && (this.password == null || this.password.isEmpty()))
            throw new IllegalStateException("SMTP password is required.");

        MimeMessage message = new MimeMessage(this.session);
        message.setFrom(new InternetAddress(this.from, true));
        InternetAddress[] addresses = new InternetAddress[recipients.size()];
        for (int i = 0; i < recipients.size(); i++)
            addresses[i] = new InternetAddress(recipients.get(i), true);

        message.setRecipients(Message.RecipientType.TO, addresses);
        message.setSubject(subject, StandardCharsets.UTF_8.name());
        message.setText(content, StandardCharsets.UTF_8.name(), isHtml ? "html" : "plain");
        message.setSentDate(new Date());
        Transport transport = this.session.getTransport("smtp");
        try {
            if (this.username != null && !this.username.isBlank()) {
                transport.connect(this.host, this.port, this.username, this.password);
            } else {
                transport.connect(this.host, this.port, null, null);
            }

            transport.sendMessage(message, message.getAllRecipients());
        } finally {
            if (transport.isConnected())
                transport.close();
        }
    }
}