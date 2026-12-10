package vn.vxnqr.nova;

import java.util.Arrays;
import java.util.Locale;

/**
 * Chan quang cao bang danh sach host da sap xep + binary search.
 * Chi chan theo ten mien (khong phan tich noi dung), chay trong shouldInterceptRequest.
 *
 * NGUYEN TAC v1.0.1 (sua bug #1): chi dua host QUANG CAO / THEO DOI that su vao danh sach.
 * KHONG chan CDN, font, ha tang thiet yeu (gstatic.com, fonts.gstatic.com, jsdelivr.net,
 * cloudfront.net, fastly.net, akamai.com, storage.googleapis.com, ggpht.com...) va KHONG
 * chan nguyen trang web (facebook.com, twitter.com, spotify.com, netflix.com, cnn.com...).
 * Danh sach cu chan ca nhung host nay nen vua lam vo trang (mat font/CSS/anh) vua thoi
 * phong bo dem "da chan quang cao". Danh sach nay da loai trung lap.
 */
public final class AdBlock {
    private AdBlock() {}

    // Danh sach da sap xep theo thu tu alphabet (de binary search).
    private static final String[] HOSTS = {
        "101order.com","123count.com","247realmedia.com","2mdn.net","33across.com",
        "360yield.com","4dsply.com","4info.com","7search.com","aaxads.com",
        "abmr.net","acint.net","addthis.com","addthisedge.com","addtoany.com",
        "adform.net","adgrx.com","adition.com","admatic.com.tr","admob.com",
        "adnxs.com","adobe-dtm.com","adobedtm.com","adroll.com","adsafeprotected.com",
        "adsense.com","adsensecustomsearchads.com","adservice.google.com","adservices.com",
        "ads.linkedin.com","ads.pubmatic.com","ads.twitter.com","ads.yahoo.com",
        "adsco.re","adsrvr.org","adswizz.com","adtech.de",
        "adtechus.com","advertising.com","adzerk.net","affiliate-b.com",
        "amazon-adsystem.com","amplitude.com","analytics.yahoo.com",
        "analytics.tiktok.com","api.amplitude.com","appboycdn.com","appier.net",
        "applovin.com","applvn.com","appsflyer.com","app-measurement.com",
        "atdmt.com","atwola.com","auditude.com","beacon.krxd.net","bidswitch.net",
        "bingads.com","bluekai.com","branch.io","branchmetrics.com","braze.com",
        "bttrack.com","burstly.com","casalemedia.com","chartbeat.com","chartbeat.net",
        "chitika.com","clicktale.com","clicktale.net","cloudflareinsights.com",
        "cnzz.com","comscore.com","connexity.net","contextweb.com",
        "convertro.com","crazyegg.com","criteo.com","criteo.net","crwdcntrl.net",
        "datadoghq.com","demdex.net","doubleclick.com","doubleclick.net",
        "doubleverify.com","dyntrk.com","effectivemeasure.net",
        "eloqua.com","ensighten.com","everesttech.net","exoclick.com","facebook.net",
        "flurry.com","fullstory.com","getclicky.com",
        "google-analytics.com","googleadservices.com","googleadsserving.cn",
        "googlesyndication.com","googletagmanager.com","googletagservices.com",
        "gumgum.com","hotjar.com","hs-analytics.net","hsadspixel.net",
        "hscollectedforms.net","imrworldwide.com","infolinks.com",
        "inner-active.mobi","inspectlet.com","intentiq.com",
        "krxd.net","liadm.com","loggly.com","luckyorange.com",
        "mathtag.com","media.net","mediavine.com","mixpanel.com",
        "moatads.com","mopub.com","mouseflow.com","mxpnl.com","narrative.io",
        "newrelic.com","nexac.com","nielsen.com","nr-data.net",
        "omtrdc.net","onesignal.com","openx.net","optimizely.com",
        "outbrain.com","pagefair.com","parsely.com","perfectaudience.com",
        "popads.net","propellerads.com",
        "pubmatic.com","quantcast.com","quantserve.com",
        "rfihub.com","rlcdn.com","rubiconproject.com","scorecardresearch.com",
        "segment.com","segment.io","serving-sys.com","sharethis.com","simpli.fi",
        "siteimprove.com","skimresources.com","smartadserver.com","smartlook.com",
        "springserve.com","statcounter.com","stats.wp.com",
        "stickyadstv.com","sumo.com","taboola.com","tagmanager.google.com","tapad.com",
        "tealiumiq.com","tns-counter.ru","tremorhub.com","triplelift.com",
        "umeng.com","undertone.com","unrulymedia.com",
        "urbanairship.com","usabilla.com","vidoomy.com","visualwebsiteoptimizer.com",
        "vungle.com","w55c.net","webcontentassessor.com","webtrends.com",
        "wootric.com","yieldmo.com","yldbt.com","zqtk.net","ad.doubleclick.net",
        "ads.adapt.tv","ads.bridgetrack.com","ads.cnn.com",
        "ads.economist.com","ads.forbes.com","ads.foxnews.com","ads.guardian.co.uk",
        "ads.nbc.com","ads.nytimes.com","ads.pandora.com","ads.reddit.com",
        "ads.spotify.com","ads.stackoverflow.com","ads.tiktok.com","ads1.msn.com",
        "ads2.msn.com","adserver.yahoo.com","adserver.aol.com","ads-serve.com",
        "adsystem.com","adtraffic.org","adviva.net","adxcel-ec2.com","adxcel.com",
        "analytics.google.com","analytics.microsoft.com","analytics.samsung.com",
        "analytics.xiaomi.com","api.mixpanel.com","api.segment.io",
        "app.adjust.com","appboy.com","appcenter.ms","appdynamics.com",
        "attribution.com","baiduad.com","beacons.gcp.gvt2.com",
        "beacons2.gvt2.com","bugsnag.com","c.bing.com","c.clarity.ms",
        "c.microsoft.com","c1.microsoft.com","cdn.taboola.com",
        "cdn.optimizely.com","cdn.segment.com","cdn.mxpnl.com",
        "cm.g.doubleclick.net","connect.facebook.net","data.flurry.com",
        "fls.doubleclick.net","ib.adnxs.com","id5-sync.com","in.treasuredata.com",
        "insights-collector.newrelic.com","js.hs-scripts.com","js.hscollectedforms.net",
        "log.optimizely.com","logx.optimizely.com","match.adsrvr.org",
        "match.sharethrough.com","metrics.icloud.com","metrics.mzstatic.com",
        "mobile-collector.newrelic.com","mobile.eum-appdynamics.com","mparticle.com",
        "nexus.ensighten.com","pagead2.googlesyndication.com","pagead.google.com",
        "partner.googleadservices.com","pixel.facebook.com","pixel.rubiconproject.com",
        "pubads.g.doubleclick.net","px.ads.linkedin.com",
        "s0.2mdn.net","s1.adform.net","s2.adform.net","sb.scorecardresearch.com",
        "securepubads.g.doubleclick.net","self.events.data.microsoft.com",
        "sessioncam.com","snap.licdn.com","ssl.google-analytics.com",
        "stats.g.doubleclick.net","t.d.adnxs.com","tags.tiqcdn.com",
        "trk.pinterest.com","trkn.us","u.openx.net","usage.trackjs.com",
        "visitormatch.com","www.google-analytics.com","www.googletagmanager.com",
        "x.bidswitch.net","z.moatads.com"
    };

    static {
        Arrays.sort(HOSTS);
    }

    /** true neu host (hoac mien cha cua no) nam trong danh sach chan. */
    public static boolean isBlocked(String url) {
        if (url == null) return false;
        String host = Util.hostOf(url);
        if (host.isEmpty()) return false;
        String h = host;
        while (true) {
            if (Arrays.binarySearch(HOSTS, h) >= 0) return true;
            int dot = h.indexOf('.');
            if (dot < 0) return false;
            h = h.substring(dot + 1);
        }
    }

    public static int ruleCount() {
        return HOSTS.length;
    }
}
