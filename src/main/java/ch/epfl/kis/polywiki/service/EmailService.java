/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.Formatter;
import com.appilis.core.mail.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;
import com.appilis.core.system.Message;
import org.slf4j.*;

import jakarta.mail.*;
import java.util.*;

/**
 * EmailService.
 */
public class EmailService
{
  private static final SubscriptionService _subscriptionService = Factory.get(SubscriptionService.class);

  private static final IMailService _mailService = Factory.get("appilis.factory.mail");

  /**
   * The log.
   */
  private static final Logger _log = LoggerFactory.getLogger(EmailService.class);

  /**
   * Private constructor, use static methods instead.
   */
  private EmailService()
  {
  }

  /**
   * Sends the subscribe confirmation email for the given page subscription.
   *
   * @param subscription the subscription.
   * @param page the subscribed wiki.
   * @param locale the user locale, used to choose the email text.
   * @throws MessagingException if the email cannot be sent.
   */
  public static void sendSubscribeForPageConfirmation(Subscription subscription, Page page, Locale locale) throws MessagingException
  {
    String url = UrlService.getSubscriptionConfirmUrl(subscription, UrlService.ABSOLUTE_CONTEXT_PATH);

    Wiki wiki = page.getWiki();

    String subject = Message.format("email.subscription.page.subject", locale, page.getTitle(), wiki.getLabel());
    String text = Message.format("email.subscription.page.text", locale, page.getTitle(), wiki.getLabel(), url);
    String fromName = Constants.MAIL_INFO_NAME;
    String fromEmail = Constants.MAIL_INFO_EMAIL;
    String toEmail = subscription.getEmail();

    sendTextMail(fromEmail, fromName, toEmail, null, subject, text);
  }

  /**
   * Sends the subscribe confirmation email for the given wiki subscription.
   *
   * @param subscription the subscription.
   * @param wiki the subscribed wiki.
   * @param locale the user locale, used to choose the email text.
   * @throws MessagingException if the email cannot be sent.
   */
  public static void sendSubscribeForWikiConfirmation(Subscription subscription, Wiki wiki, Locale locale) throws MessagingException
  {
    String url = UrlService.getSubscriptionConfirmUrl(subscription, UrlService.ABSOLUTE_CONTEXT_PATH);

    String subject = Message.format("email.subscription.wiki.subject", locale, wiki.getLabel());
    String text = Message.format("email.subscription.wiki.text", locale, wiki.getLabel(), url);
    String fromName = Constants.MAIL_INFO_NAME;
    String fromEmail = Constants.MAIL_INFO_EMAIL;
    String toEmail = subscription.getEmail();

    sendTextMail(fromEmail, fromName, toEmail, null, subject, text);
  }

  /**
   * Sends the notification when the given Lock is released.
   *
   * @param lock the released Lock.
   */
  public static void sendLockReleasedNotification(Lock lock)
  {
    Map<String, Locale> emails = lock.getWatchingEmails();

    for (String email : emails.keySet())
    {
      try
      {
        Locale locale = emails.get(email);
        Page page = lock.getPage();
        User user = lock.getUser();

        Object[] textArgs =
            {
                user.getFirstName(),
                user.getLastName(),
                page.getTitle(),
                Formatter.formatTime(new Date(), locale),
                UrlService.getPageUpdateUrl(page, UrlService.ABSOLUTE_CONTEXT_PATH)
            };

        String subject = Message.format("email.lockReleasedNotification.subject", locale, lock.getPage().getTitle());
        String text = Message.format("email.lockReleasedNotification.text", locale, textArgs);
        String fromName = Constants.MAIL_INFO_NAME;
        String fromEmail = Constants.MAIL_INFO_EMAIL;
        String toEmail = email;

        sendTextMail(fromEmail, fromName, toEmail, null, subject, text);
      }
      catch (Exception e)
      {
        // we don't want to stop for one failed email
        _log.error("Error sending lock released notification : " + e.getMessage(), e);
      }
    }
  }

  /**
   * Sends the page notification to the subscribers.
   *
   * @param archive the page.
   * @param action the action.
   */
  public static void sendPageNotification(PageArchive archive, PageArchive.ACTION action)
  {
    Locale locale = ApplicationResources.getDefaultLocale();

    Collection<Subscription> subscriptions = _subscriptionService.byPageArchive(archive);

    Wiki wiki = archive.getWiki();

    String subject = Message.format("page.observer.3." + action.toString(), locale, wiki.getLabel(), archive.getTitle());
    String text;
    String fromName = Constants.MAIL_INFO_NAME;
    String fromEmail = Constants.MAIL_INFO_EMAIL;
    String toEmail;

    Map<String, String> emails = new HashMap<String, String>();

    User user = SecurityService.getUserIfAny();

    for (Subscription subscription : subscriptions)
    {
      // we make sure that we don't send the same email twice
      if (emails.containsKey(subscription.getEmail()))
      {
        continue;
      }

      emails.put(subscription.getEmail(), subscription.getEmail());

      String viewDiffUrl = UrlService.getViewDiffUrl(archive, UrlService.ABSOLUTE_CONTEXT_PATH);
      String unsubscribeUrl = UrlService.getSubscriptionUnsubscribeUrl(subscription, UrlService.ABSOLUTE_CONTEXT_PATH);
      String firstLine = Message.format("page.observer.4." + action.toString(), locale, archive.getTitle(), wiki.getLabel(), archive.getUserLabel());

      Object[] arguments = {firstLine, viewDiffUrl, unsubscribeUrl};

      text = Message.format("email.page.text", locale, arguments);
      toEmail = subscription.getEmail();

      sendTextMail(fromEmail, fromName, toEmail, null, subject, text);
    }
  }

  /**
   * Sends the comment notification to the subscribers.
   *
   * @param comment the comment.
   */
  public static void sendCommentNotification(Comment comment)
  {
    Locale locale = ApplicationResources.getDefaultLocale();

    Page page = comment.getPage();
    Wiki wiki = page.getWiki();

    Collection<Subscription> subscriptions = _subscriptionService.byPageWithComments(page);

    String subject = Message.format("email.comment.subject", locale, page.getTitle(), wiki.getLabel());
    String fromName = Constants.MAIL_INFO_NAME;
    String fromEmail = Constants.MAIL_INFO_EMAIL;
    String unsubscribeUrl;
    String text;
    String toEmail;

    Map<String, String> emails = new HashMap<String, String>();

    for (Subscription subscription : subscriptions)
    {
      // we make sure that we don't send the same email twice
      if (emails.containsKey(subscription.getEmail()))
      {
        continue;
      }

      emails.put(subscription.getEmail(), subscription.getEmail());

      unsubscribeUrl = UrlService.getSubscriptionUnsubscribeUrl(subscription, UrlService.ABSOLUTE_CONTEXT_PATH);

      String commentUrl = UrlService.getCommentListUrl(page.getId(), UrlService.ABSOLUTE_CONTEXT_PATH);

      Object[] arguments = {page.getTitle(), wiki.getLabel(), comment.getUserLabel(), comment.getContent(), commentUrl, unsubscribeUrl};

      text = Message.format("email.comment.text", locale, arguments);
      toEmail = subscription.getEmail();

      sendTextMail(fromEmail, fromName, toEmail, null, subject, text);
    }
  }

  /**
   * Sends the given text email.
   *
   * @param fromEmail from email.
   * @param fromName from name.
   * @param toEmail to email.
   * @param toName to name.
   * @param subject the subject.
   * @param text the text.
   */
  public static void sendTextMail(String fromEmail, String fromName, String toEmail, String toName, String subject, String text)
  {
    try
    {
      _mailService.sendTextMail(fromEmail, fromName, toEmail, null, subject, text);
    }
    catch (Exception e)
    {
      // this happens when an email is not valid on
      // the local SMTP server (e.g. a user has left
      // the institution)
    }
  }
}
