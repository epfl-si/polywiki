/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

/**
 * User-agent classification (mobile / tablet / smartphone detection), used by
 * the controller base to pick the client type.
 *
 * Phase 1 of the Appilis ejection: faithful port of
 * com.appilis.core.util.UAgentInfo (binary-only libs/appilis-latest.jar),
 * API-identical so the controller base can be migrated mechanically.
 */
public class UAgentInfo {

  // User-Agent and AcceptHTTP request headers
  private String userAgent = "";
  private String httpAccept = "";

  // Detect currently only iOS devices
  public boolean isIphone = false;
  public boolean isAndroidPhone = false;
  public boolean isTierTablet = false;
  public boolean isTierIphone = false;
  public boolean isTierRichCss = false;
  public boolean isTierGenericMobile = false;

  // Initialize some initial mapped string values for device and engine detection
  public static final String engineWebKit = "webkit";
  public static final String deviceIphone = "iphone";
  public static final String deviceIpod = "ipod";
  public static final String deviceIpad = "ipad";
  public static final String deviceMacPpc = "macintosh"; //Used for disambiguation of Apple desktop vs tablet
  public static final String deviceAndroid = "android";
  public static final String deviceGoogleTV = "googletv";
  public static final String deviceXoom = "xoom"; //Motorola Xoom tablet
  public static final String deviceHtcFlyer = "htc_flyer"; //HTC Flyer tablet

  public static final String deviceSymbian = "symbian";
  public static final String deviceS60 = "series60";
  public static final String deviceS70 = "series70";
  public static final String deviceS80 = "series80";
  public static final String deviceS90 = "series90";

  public static final String deviceWinPhone7 = "windows phone os 7";
  public static final String deviceWinMob = "windows ce";
  public static final String deviceWindows = "windows";
  public static final String deviceIeMob = "iemobile";
  public static final String devicePpc = "ppc"; //Stands for Pocket PC
  public static final String enginePie = "wm5 pie"; //An old Windows Mobile

  public static final String deviceBB = "blackberry";
  public static final String vndRIM = "vnd.rim"; //Detectable when BB devices serve their specialized vnd.rim MIME types
  public static final String deviceBBStorm = "blackberry95"; //Storm 1 and 2
  public static final String deviceBBBold = "blackberry97"; //Bold 97x0 (non-touch)
  public static final String deviceBBBoldTouch = "blackberry 99"; //Bold 99x0 (touch)
  public static final String deviceBBTour = "blackberry96"; //Tour 1
  public static final String deviceBBCurve = "blackberry89"; //Curve 2
  public static final String deviceBBCurveTouch = "blackberry 938"; //Curve Touch 9380
  public static final String deviceBBTorch = "blackberry 98"; //Torch 1
  public static final String deviceBBPlaybook = "playbook"; //PlayBook tablet

  public static final String devicePalm = "palm";
  public static final String deviceWebOS = "webos"; //Palm's new WebOS
  public static final String deviceWebOShp = "hpwos"; //HP's touch of WebOS

  public static final String engineBlazer = "blazer"; //Old Palm
  public static final String engineXiino = "xiino"; //Another old Palm

  public static final String deviceKindle = "kindle"; //Amazon Kindle, eInk one
  public static final String engineSilk = "silk"; //Amazon's updated Silk browser for Kindle Fire

  // Initialize our known mobile device user agent keywords.
  public static final String deviceNuvifone = "nuvifone"; //Garmin Nuvifone

  public static final String vndwap = "vnd.wap"; // WAP 1.x
  public static final String wml = "wml"; // WML markup

  public static final String deviceTablet = "tablet"; // Generic term for slate/tablet devices
  public static final String deviceBrew = "brew";
  public static final String deviceDanger = "danger";
  public static final String deviceHiptop = "hiptop";
  public static final String devicePlaystation = "playstation";
  public static final String deviceNintendoDs = "nitro";
  public static final String deviceNintendo = "nintendo";
  public static final String deviceWii = "wii";
  public static final String deviceXbox = "xbox";
  public static final String deviceArchos = "archos";

  public static final String engineOpera = "opera"; //The 'Opera' keyword must be the last one checked

  public static final String engineNetfront = "netfront";
  public static final String engineUpBrowser = "up.browser"; //Openwave's Up.Browser
  public static final String engineOpenWeb = "openweb"; //Openwave's OpenWeb
  public static final String deviceMidp = "midp"; //A known Java platform
  public static final String uplink = "up.link";

  public static final String engineTelecaQ = "teleca q"; //A feature-phone browser
  public static final String devicePda = "pda";
  public static final String mini = "mini"; //Operas Mini browser
  public static final String mobile = "mobile"; // Atoms 'mobile' keyword
  public static final String mobi = "mobi"; // The '.mobi' TLD

  // Services that can announce a mobile devices
  public static final String maemo = "maemo";
  public static final String linux = "linux";
  public static final String qtembedded = "qt embedded"; //Sony Mylo 1
  public static final String mylocom2 = "com2"; //Sony Mylo 2

  // Manufacturers
  public static final String manuSonyEricsson = "sonyericsson";
  public static final String manuericsson = "ericsson";
  public static final String manuSamsung1 = "sec-sgh";
  public static final String manuSony = "sony";
  public static final String manuHtc = "htc";

  // Service providers
  public static final String svcDocomo = "docomo";
  public static final String svcKddi = "kddi";
  public static final String svcVodafone = "vodafone";

  public static final String disUpdate = "update"; //pda

  /**
   * Initialize the <code>UAgentInfo</code> with user agent and accept headers.
   */
  public UAgentInfo(String userAgent, String httpAccept) {
    if (userAgent != null) {
      this.userAgent = userAgent.toLowerCase();
    }
    if (httpAccept != null) {
      this.httpAccept = httpAccept.toLowerCase();
    }

    // initialize the device scan
    this.initDeviceScan();
  }

  /**
   * Provides a publicly accessible way to get the current user agent.
   */
  public String getUserAgent() {
    return this.userAgent;
  }

  /**
   * Provides a publicly accessible way to get the Accept header.
   */
  public String getHttpAccept() {
    return this.httpAccept;
  }

  /**
   * Provides a publicly accessible way to get the iPhone state.
   */
  public boolean getIsIphone() {
    return this.isIphone;
  }

  /**
   * Provides a publicly accessible way to get the tablet state.
   */
  public boolean getIsTierTablet() {
    return this.isTierTablet;
  }

  /**
   * Provides a publicly accessible way to get the iPhone/iPod/Android state.
   */
  public boolean getIsTierIphone() {
    return this.isTierIphone;
  }

  /**
   * Provides a publicly accessible way to get the rich CSS state.
   */
  public boolean getIsTierRichCss() {
    return this.isTierRichCss;
  }

  /**
   * Provides a publicly accessible way to get the generic mobile state.
   */
  public boolean getIsTierGenericMobile() {
    return this.isTierGenericMobile;
  }

  /**
   * Initializes the device scan and sets the tier flags.
   */
  public void initDeviceScan() {
    this.isIphone = this.detectIphoneOrIpod();
    this.isAndroidPhone = this.detectAndroidPhone();
    this.isTierTablet = this.detectTierTablet();
    this.isTierIphone = this.detectTierIphone();
    this.isTierRichCss = this.detectTierRichCss();
    this.isTierGenericMobile = this.detectTierOtherPhones();
  }

  /**
   * Detects if the current device is an iPhone.
   */
  public boolean detectIphone() {
    // The iPod touch says it's an iPhone! So we distinguish it.
    if (this.userAgent.indexOf(deviceIphone) != -1 && !this.detectIpad() && !this.detectIpod()) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is an iPod Touch.
   */
  public boolean detectIpod() {
    if (this.userAgent.indexOf(deviceIpod) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is an iPad tablet.
   */
  public boolean detectIpad() {
    if (this.userAgent.indexOf(deviceIpad) != -1 && this.detectWebkit()) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is an iPhone or iPod Touch.
   */
  public boolean detectIphoneOrIpod() {
    // We repeat the searches for the iPhone and iPod because their user agent strings differ.
    if (this.userAgent.indexOf(deviceIphone) != -1 || this.userAgent.indexOf(deviceIpod) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects *any* iOS device: iPhone, iPod Touch, iPad.
   */
  public boolean detectIos() {
    if (this.detectIphoneOrIpod() || this.detectIpad()) {
      return true;
    }
    return false;
  }

  /**
   * Detects *any* Android OS device.
   */
  public boolean detectAndroid() {
    if (this.userAgent.indexOf(deviceAndroid) != -1 || this.detectGoogleTV()) {
      return true;
    }
    // Special check for the HTC Flyer 7" tablet. It should report here.
    if (this.userAgent.indexOf(deviceHtcFlyer) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is a smallish Android OS device.
   */
  public boolean detectAndroidPhone() {
    if (this.detectAndroid() && this.userAgent.indexOf(mobile) != -1) {
      return true;
    }
    if (this.detectOperaAndroidPhone()) {
      return true;
    }
    // Special check for the HTC Flyer 7" tablet. It should report here.
    if (this.userAgent.indexOf(deviceHtcFlyer) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is a large-screen Android OS device (tablet).
   */
  public boolean detectAndroidTablet() {
    // First, let's confirm it's Android.
    if (!this.detectAndroid()) {
      return false;
    }

    // Special check for Opera mobile browser. It should NOT report here.
    if (this.detectOperaMobile()) {
      return false;
    }

    // Special check for the HTC Flyer 7" tablet. It should NOT report here.
    if (this.userAgent.indexOf(deviceHtcFlyer) != -1) {
      return false;
    }

    // Otherwise, assume it's an Android tablet (or larger).
    if (this.userAgent.indexOf(mobile) > -1) {
      return false;
    }
    return true;
  }

  /**
   * Detects if the current device is an Android OS device using the WebKit browser.
   */
  public boolean detectAndroidWebKit() {
    if (this.detectAndroid() && this.detectWebkit()) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is a GoogleTV device.
   */
  public boolean detectGoogleTV() {
    if (this.userAgent.indexOf(deviceGoogleTV) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is based on WebKit.
   */
  public boolean detectWebkit() {
    if (this.userAgent.indexOf(engineWebKit) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is the S60 Open Source Browser.
   */
  public boolean detectS60OssBrowser() {
    // First, test for WebKit, then add some diagnostic keywords for specific mobile devices.
    if (this.detectWebkit() && (this.userAgent.indexOf(deviceSymbian) != -1 || this.userAgent.indexOf(deviceS60) != -1)) {
      return true;
    }
    return false;
  }

  /**
   * Detects Symbian OS devices.
   */
  public boolean detectSymbianOS() {
    if (this.userAgent.indexOf(deviceSymbian) != -1 || this.userAgent.indexOf(deviceS60) != -1 || this.userAgent.indexOf(deviceS70) != -1
        || this.userAgent.indexOf(deviceS80) != -1 || this.userAgent.indexOf(deviceS90) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is a Windows Phone 7 device.
   */
  public boolean detectWindowsPhone7() {
    if (this.userAgent.indexOf(deviceWinPhone7) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is a Windows Mobile device.
   */
  public boolean detectWindowsMobile() {
    if (this.detectWindowsPhone7()) {
      return false;
    }
    // Most device detection of Windows Mobile devices is done here.
    if (this.userAgent.indexOf(deviceWinMob) != -1 || this.userAgent.indexOf(deviceIeMob) != -1 || this.userAgent.indexOf(enginePie) != -1
        || (this.userAgent.indexOf(manuHtc) != -1 && this.userAgent.indexOf(deviceWindows) != -1)
        || (this.detectWapWml() && this.userAgent.indexOf(deviceWindows) != -1)) {
      return true;
    }

    // Then, more discriminately, check for Pocket PC with a smartphone-ish screen.
    if (this.userAgent.indexOf(devicePpc) != -1 && this.userAgent.indexOf(deviceMacPpc) == -1) {
      return true;
    }

    return false;
  }

  /**
   * Detects if the current browser is a BlackBerry of some sort.
   */
  public boolean detectBlackBerry() {
    if (this.userAgent.indexOf(deviceBB) != -1 || this.httpAccept.indexOf(vndRIM) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is a BlackBerry PlayBook tablet.
   */
  public boolean detectBlackBerryTablet() {
    if (this.userAgent.indexOf(deviceBBPlaybook) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is a BlackBerry device with WebKit-based browser.
   */
  public boolean detectBlackBerryWebKit() {
    if (this.detectBlackBerry() && this.userAgent.indexOf(engineWebKit) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is a BlackBerry Touch device, such as the Storm, Torch, or Bold Touch.
   */
  public boolean detectBlackBerryTouch() {
    if (this.detectBlackBerry()
        && (this.userAgent.indexOf(deviceBBStorm) != -1 || this.userAgent.indexOf(deviceBBTorch) != -1
            || this.userAgent.indexOf(deviceBBBoldTouch) != -1 || this.userAgent.indexOf(deviceBBCurveTouch) != -1)) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is a BlackBerry device with a high-feature OS and browser.
   */
  public boolean detectBlackBerryHigh() {
    // Older versions of the BlackBerry are not supported.
    if (this.detectBlackBerryWebKit()) {
      return false;
    }
    if (this.detectBlackBerry()) {
      if (this.detectBlackBerryTouch() || this.userAgent.indexOf(deviceBBBold) != -1 || this.userAgent.indexOf(deviceBBTour) != -1
          || this.userAgent.indexOf(deviceBBCurve) != -1) {
        return true;
      }
      return false;
    }
    return false;
  }

  /**
   * Detects if the current browser is a BlackBerry device with a lower-feature OS and browser.
   */
  public boolean detectBlackBerryLow() {
    if (this.detectBlackBerry()) {
      // Assume that if it's not in the High tier, then it's Low.
      if (this.detectBlackBerryHigh() || this.detectBlackBerryWebKit()) {
        return false;
      }
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is on a PalmOS device.
   */
  public boolean detectPalmOS() {
    // Most device detection of Palm devices is done here. Make sure it's NOT WebOS first.
    if (this.userAgent.indexOf(devicePalm) != -1 || this.userAgent.indexOf(engineBlazer) != -1 || this.userAgent.indexOf(engineXiino) != -1) {
      // Make sure it's not WebOS first.
      if (this.detectPalmWebOS()) {
        return false;
      }
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is on a Palm device running the new WebOS.
   */
  public boolean detectPalmWebOS() {
    if (this.userAgent.indexOf(deviceWebOS) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is on an HP tablet running WebOS.
   */
  public boolean detectWebOSTablet() {
    if (this.userAgent.indexOf(deviceWebOShp) != -1 && this.userAgent.indexOf(deviceTablet) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is a Garmin Nuvifone.
   */
  public boolean detectGarminNuvifone() {
    if (this.userAgent.indexOf(deviceNuvifone) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects a device that is likely to be capable of a rich, "smartphone-like" Web experience.
   */
  public boolean detectSmartphone() {
    // Exclude certain devices to avoid false positives.
    if (this.isTierTablet) {
      return false;
    }

    // The following devices are considered smartphones.
    if (this.isIphone || this.isAndroidPhone || this.isTierIphone || this.detectS60OssBrowser() || this.detectSymbianOS()
        || this.detectWindowsMobile() || this.detectWindowsPhone7() || this.detectBlackBerry() || this.detectPalmWebOS()
        || this.detectPalmOS() || this.detectGarminNuvifone()) {
      return true;
    }

    return false;
  }

  /**
   * Detects if the current device is a Brew-powered device.
   */
  public boolean detectBrewDevice() {
    if (this.userAgent.indexOf(deviceBrew) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is the Danger Hiptop browser.
   */
  public boolean detectDangerHiptop() {
    if (this.userAgent.indexOf(deviceDanger) != -1 || this.userAgent.indexOf(deviceHiptop) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current browser is Opera Mobile or Mini.
   */
  public boolean detectOperaMobile() {
    if (this.userAgent.indexOf(engineOpera) != -1 && (this.userAgent.indexOf(mini) != -1 || this.userAgent.indexOf(mobi) != -1)) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is an Android phone running the Opera Mobile browser.
   */
  public boolean detectOperaAndroidPhone() {
    if (this.userAgent.indexOf(engineOpera) != -1 && this.userAgent.indexOf(deviceAndroid) != -1 && this.userAgent.indexOf(mobi) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is an Android tablet running the Opera Mobile browser.
   */
  public boolean detectOperaAndroidTablet() {
    if (this.userAgent.indexOf(engineOpera) != -1 && this.userAgent.indexOf(deviceAndroid) != -1 && this.userAgent.indexOf(deviceTablet) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects whether the device supports WAP or WML.
   */
  public boolean detectWapWml() {
    if (this.httpAccept.indexOf(vndwap) != -1 || this.httpAccept.indexOf(wml) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is an e-book reader (e.g. Amazon Kindle).
   */
  public boolean detectKindle() {
    if (this.userAgent.indexOf(deviceKindle) != -1 && !this.detectAndroid()) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current Amazon device has the updated Silk browser.
   */
  public boolean detectAmazonSilk() {
    if (this.userAgent.indexOf(engineSilk) != -1) {
      return true;
    }
    return false;
  }

  /**
   * A quick-and-dirty quick detect of mobile devices.
   */
  public boolean detectMobileQuick() {
    // Ordered by likelihood of exact matching.
    if (this.isTierTablet) {
      return false;
    }

    if (this.detectSmartphone()) {
      return true;
    }

    if (this.detectWapWml() || this.detectBrewDevice() || this.detectOperaMobile()) {
      return true;
    }

    if (this.userAgent.indexOf(engineNetfront) != -1 || this.userAgent.indexOf(engineUpBrowser) != -1
        || this.userAgent.indexOf(engineOpenWeb) != -1) {
      return true;
    }

    if (this.detectDangerHiptop() || this.detectMidpCapable() || this.detectMaemoTablet() || this.detectArchos()) {
      return true;
    }

    if ((this.userAgent.indexOf(devicePda) != -1) && (this.userAgent.indexOf(disUpdate) < 0)) {
      return true;
    }

    // Quick detection of the MiFi and similar.
    if (this.userAgent.indexOf(mobile) != -1) {
      return true;
    }

    // We also look for Kindle devices.
    if (this.detectKindle() || this.detectAmazonSilk()) {
      return true;
    }

    return false;
  }

  /**
   * Detects if the current device is a Sony Playstation.
   */
  public boolean detectSonyPlaystation() {
    if (this.userAgent.indexOf(devicePlaystation) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is a Nintendo device.
   */
  public boolean detectNintendo() {
    if (this.userAgent.indexOf(deviceNintendo) != -1 || this.userAgent.indexOf(deviceWii) != -1
        || this.userAgent.indexOf(deviceNintendoDs) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is an Microsoft Xbox.
   */
  public boolean detectXbox() {
    if (this.userAgent.indexOf(deviceXbox) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is a game console (Playstation, Wii, or Xbox).
   */
  public boolean detectGameConsole() {
    if (this.detectSonyPlaystation() || this.detectNintendo() || this.detectXbox()) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device supports MIDP, a mobile Java technology.
   */
  public boolean detectMidpCapable() {
    if (this.userAgent.indexOf(deviceMidp) != -1 || this.httpAccept.indexOf(deviceMidp) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is on one of the Maemo-based Nokia Internet Tablets.
   */
  public boolean detectMaemoTablet() {
    if (this.userAgent.indexOf(maemo) != -1) {
      return true;
    }
    // For the Nokia N810, the user agent must contain 'Linux', but nothing else from the following.
    else if (this.userAgent.indexOf(linux) != -1 && this.userAgent.indexOf(deviceTablet) != -1 && !this.detectWebOSTablet()
        && !this.detectAndroid()) {
      return true;
    }

    return false;
  }

  /**
   * Detects if the current device is an Archos media player/Internet tablet.
   */
  public boolean detectArchos() {
    if (this.userAgent.indexOf(deviceArchos) != -1) {
      return true;
    }
    return false;
  }

  /**
   * Detects if the current device is an Internet-capable game console.
   */
  public boolean detectSonyMylo() {
    if (this.userAgent.indexOf(manuSony) != -1 && (this.userAgent.indexOf(qtembedded) != -1 || this.userAgent.indexOf(mylocom2) != -1)) {
      return true;
    }
    return false;
  }

  /**
   * The longer and more thorough catches of mobile devices.
   */
  public boolean detectMobileLong() {
    if (this.detectMobileQuick() || this.detectGameConsole() || this.detectSonyMylo()) {
      return true;
    }

    // Detect many mobile device user agent keywords.
    if (this.userAgent.indexOf(uplink) != -1 || this.userAgent.indexOf(manuSonyEricsson) != -1 || this.userAgent.indexOf(manuericsson) != -1
        || this.userAgent.indexOf(manuSamsung1) != -1 || this.userAgent.indexOf(svcDocomo) != -1 || this.userAgent.indexOf(svcKddi) != -1
        || this.userAgent.indexOf(svcVodafone) != -1) {
      return true;
    }

    return false;
  }

  /**
   * The longest and most thorough check of tablet devices.
   */
  public boolean detectTierTablet() {
    if (this.detectIpad() || this.detectAndroidTablet() || this.detectBlackBerryTablet() || this.detectWebOSTablet()) {
      return true;
    }
    return false;
  }

  /**
   * The best way to detect ANY mobile device with a smartphone-grade browser.
   */
  public boolean detectTierIphone() {
    if (this.isIphone || this.isAndroidPhone || (this.detectBlackBerryWebKit() && this.detectBlackBerryTouch())
        || this.detectWindowsPhone7() || this.detectPalmWebOS() || this.detectGarminNuvifone()) {
      return true;
    }
    return false;
  }

  /**
   * The best way to detect ANY mobile device capable of a rich CSS experience.
   */
  public boolean detectTierRichCss() {
    boolean result = false;

    // Ordered by likelihood. Exclude the iPhone tier devices.
    if (this.detectMobileQuick() && !this.detectTierIphone() && !this.detectKindle()
        && (this.detectWebkit() || this.detectS60OssBrowser() || this.detectBlackBerryHigh() || this.detectWindowsMobile()
            || this.userAgent.indexOf(engineTelecaQ) != -1)) {
      result = true;
    }
    return result;
  }

  /**
   * The best way to detect ANY structured or unstructured mobile device.
   */
  public boolean detectTierOtherPhones() {
    // Exclude devices in the other 2 categories first.
    if (this.detectMobileLong() && !this.detectTierIphone() && !this.detectTierRichCss()) {
      return true;
    }
    return false;
  }
}
