package com.mrx.meloloadsblock;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.net.VpnService;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Locale;

public class AdBlockVpnService extends VpnService {
    public static final String ACTION_START = "com.mrx.meloloadsblock.START";
    public static final String ACTION_STOP = "com.mrx.meloloadsblock.STOP";
    private static final String CHANNEL = "melolo_filter";
    private static final String DNS_SERVER = "1.1.1.1";
    private volatile boolean running = false;
    private ParcelFileDescriptor tun;
    private Thread worker;

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopVpn();
            return START_NOT_STICKY;
        }
        startForeground(7, buildNotification());
        if (!running) startVpn();
        return START_STICKY;
    }

    private Notification buildNotification() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "Melolo Ads Block", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        return b.setContentTitle("Melolo Ads Block")
                .setContentText("DNS protection is active")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setOngoing(true).build();
    }

    private void startVpn() {
        try {
            Builder builder = new Builder()
                    .setSession("Melolo Ads Block")
                    .addAddress("10.77.0.1", 32)
                    .addDnsServer("10.77.0.2")
                    .addRoute("10.77.0.2", 32)
                    .addAllowedApplication("com.worldance.drama")
                    .setMtu(1500);
            tun = builder.establish();
            if (tun == null) { stopVpn(); return; }
            running = true;
            worker = new Thread(this::runDnsLoop, "MeloloDnsWorker");
            worker.start();
        } catch (Exception e) {
            stopVpn();
        }
    }

    private void runDnsLoop() {
        byte[] packet = new byte[32767];
        try (FileInputStream in = new FileInputStream(tun.getFileDescriptor());
             FileOutputStream out = new FileOutputStream(tun.getFileDescriptor())) {
            while (running) {
                int length = in.read(packet);
                if (length < 28) continue;
                byte[] response = handleDnsPacket(packet, length);
                if (response != null) out.write(response);
            }
        } catch (Exception ignored) {
        } finally {
            running = false;
            closeTun();
            stopForeground(true);
            stopSelf();
        }
    }

    private byte[] handleDnsPacket(byte[] p, int len) {
        try {
            int version = (p[0] >> 4) & 0x0f;
            int ihl = (p[0] & 0x0f) * 4;
            if (version != 4 || ihl < 20 || len < ihl + 8) return null;
            int protocol = p[9] & 0xff;
            if (protocol != 17) return null;
            int srcPort = u16(p, ihl);
            int dstPort = u16(p, ihl + 2);
            int udpLen = u16(p, ihl + 4);
            if (dstPort != 53 || udpLen < 20 || ihl + udpLen > len) return null;
            int dnsOffset = ihl + 8;
            int dnsLen = udpLen - 8;
            byte[] query = new byte[dnsLen];
            System.arraycopy(p, dnsOffset, query, 0, dnsLen);
            String domain = readQuestionName(query);
            byte[] answer;
            if (domain != null && isBlocked(domain)) {
                answer = blockedDnsResponse(query);
            } else {
                answer = forwardDns(query);
            }
            if (answer == null) return null;
            return buildIpv4UdpResponse(p, ihl, srcPort, dstPort, answer);
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] forwardDns(byte[] query) {
        DatagramSocket socket = null;
        try {
            socket = new DatagramSocket();
            protect(socket);
            socket.setSoTimeout(2500);
            byte[] server = InetAddress.getByName(DNS_SERVER).getAddress();
            DatagramPacket q = new DatagramPacket(query, query.length, InetAddress.getByAddress(server), 53);
            socket.send(q);
            byte[] buf = new byte[4096];
            DatagramPacket r = new DatagramPacket(buf, buf.length);
            socket.receive(r);
            byte[] result = new byte[r.getLength()];
            System.arraycopy(buf, 0, result, 0, r.getLength());
            return result;
        } catch (Exception e) {
            return null;
        } finally {
            if (socket != null) socket.close();
        }
    }

    private byte[] blockedDnsResponse(byte[] q) {
        if (q.length < 12) return null;
        int end = questionEnd(q);
        if (end < 0) return null;
        int type = u16(q, end - 4);
        byte[] out = new byte[end + (type == 1 ? 16 : type == 28 ? 28 : 0)];
        System.arraycopy(q, 0, out, 0, end);
        out[2] = (byte)0x81;
        out[3] = (byte)0x80;
        out[4] = 0; out[5] = 1;
        out[6] = 0; out[7] = (byte)((type == 1 || type == 28) ? 1 : 0);
        out[8] = 0; out[9] = 0; out[10] = 0; out[11] = 0;
        if (type == 1) {
            int x = end;
            out[x++] = (byte)0xc0; out[x++] = 0x0c;
            out[x++] = 0; out[x++] = 1; out[x++] = 0; out[x++] = 1;
            out[x++] = 0; out[x++] = 0; out[x++] = 0x0e; out[x++] = 0x10;
            out[x++] = 0; out[x++] = 4;
            out[x++] = 0; out[x++] = 0; out[x++] = 0; out[x] = 0;
        } else if (type == 28) {
            int x = end;
            out[x++] = (byte)0xc0; out[x++] = 0x0c;
            out[x++] = 0; out[x++] = 28; out[x++] = 0; out[x++] = 1;
            out[x++] = 0; out[x++] = 0; out[x++] = 0x0e; out[x++] = 0x10;
            out[x++] = 0; out[x++] = 16;
            for (int i = 0; i < 16; i++) out[x++] = 0;
        }
        return out;
    }

    private int questionEnd(byte[] dns) {
        if (dns.length < 17) return -1;
        int i = 12;
        while (i < dns.length && dns[i] != 0) {
            int n = dns[i] & 0xff;
            if ((n & 0xc0) != 0 || n > 63 || i + n >= dns.length) return -1;
            i += n + 1;
        }
        if (i + 5 > dns.length) return -1;
        return i + 5;
    }

    private String readQuestionName(byte[] dns) {
        int end = questionEnd(dns);
        if (end < 0) return null;
        StringBuilder s = new StringBuilder();
        int i = 12;
        while (i < dns.length && dns[i] != 0) {
            int n = dns[i++] & 0xff;
            if (n > 63 || i + n > dns.length) return null;
            if (s.length() > 0) s.append('.');
            for (int j = 0; j < n; j++) s.append((char)(dns[i++] & 0xff));
        }
        return s.toString().toLowerCase(Locale.ROOT);
    }

    private boolean isBlocked(String domain) {

    String d = domain.toLowerCase(Locale.ROOT);

    String[] blocked = {
            // Google Ads
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "adservice.google.com",
            "googleusercontent.com",

            // Ad networks
            "adnxs.com",
            "applovin.com",
            "unityads.unity3d.com",
            "isnssdk.com",
            "pipopay.com",
            "purehomeidn.net",
            "adtiming.com",
            "unity3d.com",
            "vungle.com",
            "ironsrc.com",
            "moloco.com",
            "pangle.io",
            "fizzopic.org",
            "byteoversea.com",
            "tmtreader.com",
            "facebook.com",
            "akamai.net",
            "ibytedtos.com",
            "i18n-pglstatp.com",
            "sf16-static.i18n-pglstatp.com",
            
            // Newdomain
            "share-sg.isnssdk.com",
            "p16-novel-sg.ibyteimg.com",
            "tnc16-alisg.isnssdk.com",
            "p19-novel-sg.ibyteimg.com",
            "u1gdzm-launches.appsflyersdk.com",
            "mssdk-s.byteintl.com",
            "log16-normal-alisg.tiktokv.com",
            "imasdk.googleapis.com",
            "manifest.googlevideo.com",
            "www.gstatic.com",
            "fonts.gstatic.com",
            "i.isnssdk.com",
            "mon.isnssdk.com",
            "p16-novel-sg.ibyteimg.com",
            "isnssdk.com",
            "ibyteimg.com",
            "appsflyersdk.com",
            "byteintl.com",
            "tiktokv.com",
            "byteintlapi.com",
            "firebaselogging.googleapis.com",
            "www.googletagservices.com",
            "fonts.googleapis.com",
            "googleapis.com",
            "googletagservices.com",
            "q",
            "v19-ml.melolostatic.com",
            "p16-common-sign.tiktokcdn.com",
            "v16-ml.melolostatic.com",
            "lf-fizzo-cdn.fizzo.org",
            "fizzo.org",
            
            // Alternatif jaringan iklan
            "doubleverify.com",
            "applvn.com",
            "tiktokpangle-b.us",
            "inmobi.com",
            "taxssp.com",
            "liftoff.io",
            "taxsdk.com",
            "taxsdkgo.com",
            "mtgglobals.com",
            "config.ssp.taxsdk.com",
            "config.ssp.taxsdkgo.com",

            // Pangle additional endpoint
            "tiktokpangle.us",

            // InMobi
            "inmobicdn.net",
            "supply.inmobicdn.net",
            "i.l-new.inmobicdn.net",

            // Moloco creative delivery
            "adsmoloco.com",
            "cdn-f.adsmoloco.com",
            "noti-asia.adsmoloco.com",

            // Liftoff
            "impression-asia.liftoff.io",
            "adexp.liftoff.io",
            "cdn.liftoff-creatives.io",
            "click.liftoff.io",
            "liftoff.io",
    };

    for (String item : blocked) {
        if (d.equals(item) || d.endsWith("." + item)) {
            return true;
        }
    }

    return false;
    }

    private byte[] buildIpv4UdpResponse(byte[] req, int ihl, int srcPort, int dstPort, byte[] dns) {
        int udpLength = 8 + dns.length;
        int total = ihl + udpLength;
        byte[] out = new byte[total];
        System.arraycopy(req, 0, out, 0, ihl);
        out[2] = (byte)(total >> 8); out[3] = (byte)total;
        out[6] = (byte)(req[6] & 0x40); out[7] = 0;
        for (int i = 0; i < 4; i++) {
            out[12+i] = req[16+i];
            out[16+i] = req[12+i];
        }
        out[10] = 0; out[11] = 0;
        int ipSum = checksum(out, 0, ihl);
        out[10] = (byte)(ipSum >> 8); out[11] = (byte)ipSum;
        int u = ihl;
        out[u] = (byte)(dstPort >> 8); out[u+1] = (byte)dstPort;
        out[u+2] = (byte)(srcPort >> 8); out[u+3] = (byte)srcPort;
        out[u+4] = (byte)(udpLength >> 8); out[u+5] = (byte)udpLength;
        out[u+6] = 0; out[u+7] = 0;
        System.arraycopy(dns, 0, out, u+8, dns.length);
        return out;
    }

    private int checksum(byte[] b, int off, int len) {
        long sum = 0;
        for (int i = off; i < off + len; i += 2) {
            int word = (b[i] & 0xff) << 8;
            if (i + 1 < off + len) word |= b[i+1] & 0xff;
            sum += word;
        }
        while ((sum >> 16) != 0) sum = (sum & 0xffff) + (sum >> 16);
        return (int)(~sum) & 0xffff;
    }

    private int u16(byte[] b, int i) { return ((b[i] & 0xff) << 8) | (b[i+1] & 0xff); }

    private void stopVpn() {
        running = false;
        if (worker != null) worker.interrupt();
        closeTun();
        stopForeground(true);
        stopSelf();
    }

    private void closeTun() {
        try { if (tun != null) tun.close(); } catch (Exception ignored) {}
        tun = null;
    }

    @Override public void onDestroy() {
        stopVpn();
        super.onDestroy();
    }
}
