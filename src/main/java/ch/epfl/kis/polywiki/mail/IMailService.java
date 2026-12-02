/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.mail;

import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * The mail contract: implemented by
 * {@link ch.epfl.kis.polywiki.mail.impl.JavamailService} and resolved by the
 * Factory from the "appilis.factory.mail" property. Phase 7 of the Appilis
 * ejection: faithful port of com.appilis.core.mail.IMailService.
 */
public interface IMailService {

  void setSmtpHost(String smtpHost);

  void setProperty(String name, String value);

  void sendTextMail(String from, String to, String subject, String text);

  void sendTextMail(String fromEmail, String fromLabel, String toEmail, String toLabel, String subject, String text);

  void sendTextEmail(InternetAddress from, InternetAddress to, String subject, String text);

  void send(Message message);

  MimeMessage getTextMimeMessage(String fromEmail, String fromLabel, String toEmail, String toLabel, String subject, String text);
}
