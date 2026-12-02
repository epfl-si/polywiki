/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.mail.impl;

import java.util.Properties;

import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import ch.epfl.kis.polywiki.mail.IMailService;
import ch.epfl.kis.polywiki.system.Config;

/**
 * The javamail-backed mail service, selected by the "appilis.factory.mail"
 * property. The session and the system properties are JVM-singletons; the
 * smtp host defaults to localhost until {@link #setSmtpHost} runs at boot.
 * Phase 7 of the Appilis ejection: faithful port of
 * com.appilis.core.mail.impl.JavamailService (the Config reads moved to the
 * polywiki registry).
 */
public class JavamailService extends BaseMailService {

  private static final Properties _properties = System.getProperties();
  private static final Session _session = Session.getDefaultInstance(_properties);

  public Session getSession() {
    return _session;
  }

  @Override
  public void setSmtpHost(String smtpHost) {
    if (smtpHost == null) {
      throw new RuntimeException("Smtp host cannot be null");
    }
    _properties.put("mail.smtp.host", smtpHost);
  }

  @Override
  public void setProperty(String name, String value) {
    _properties.put(name, value);
  }

  @Override
  public void sendTextMail(String from, String to, String subject, String text) {
    try {
      sendTextEmail(new InternetAddress(from), new InternetAddress(to), subject, text);
    }
    catch (MessagingException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void sendTextMail(String fromEmail, String fromLabel, String toEmail, String toLabel, String subject, String text) {
    try {
      sendTextEmail(new InternetAddress(fromEmail, fromLabel), new InternetAddress(toEmail, toLabel), subject, text);
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void sendTextEmail(InternetAddress from, InternetAddress to, String subject, String text) {
    try {
      String encoding = Config.get("appilis.site.encoding");
      MimeMessage message = new MimeMessage(_session);
      message.setFrom(from);
      message.addRecipient(Message.RecipientType.TO, to);
      message.setSubject(subject, encoding);
      message.setText(text, encoding);
      Transport.send(message);
    }
    catch (MessagingException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void send(Message message) {
    try {
      Transport.send(message);
    }
    catch (MessagingException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public MimeMessage getTextMimeMessage(String fromEmail, String fromLabel, String toEmail, String toLabel, String subject, String text) {
    try {
      String encoding = Config.get("appilis.site.encoding");
      MimeMessage message = new MimeMessage(_session);
      message.setFrom(new InternetAddress(fromEmail, fromLabel));
      message.addRecipient(Message.RecipientType.TO, new InternetAddress(toEmail, toLabel));
      message.setSubject(subject, encoding);
      message.setText(text, encoding);
      return message;
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  static {
    _properties.put("mail.smtp.host", "localhost");
  }
}
