package ec.edu.uce.libros;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Enumeration;

@ApplicationScoped
public class InstanceInfoService {

    public record InstanceInfo(String hostname, String ipPrivada) {}

    private InstanceInfo info;

    @PostConstruct
    void init() {
        String hostname = null;
        String ip = null;

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofMillis(500))
                    .build();

            HttpRequest tokenReq = HttpRequest.newBuilder()
                    .uri(URI.create("http://169.254.169.254/latest/api/token"))
                    .timeout(Duration.ofMillis(500))
                    .header("X-aws-ec2-metadata-token-ttl-seconds", "21600")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> tokenRes = client.send(tokenReq, HttpResponse.BodyHandlers.ofString());
            if (tokenRes.statusCode() == 200) {
                String token = tokenRes.body();
                hostname = fetchMetadata(client, token, "local-hostname");
                ip = fetchMetadata(client, token, "local-ipv4");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception ignored) {
            // Ejecución local fuera de EC2: usa respaldo del sistema operativo.
        }

        if (hostname == null || hostname.isBlank() || ip == null || ip.isBlank()) {
            try {
                InetAddress local = InetAddress.getLocalHost();
                if (hostname == null || hostname.isBlank()) {
                    hostname = local.getHostName();
                }
                if (ip == null || ip.isBlank()) {
                    ip = local.isLoopbackAddress() ? firstNonLoopbackIpv4() : local.getHostAddress();
                }
            } catch (Exception ignored) {
                hostname = hostname != null ? hostname : "unknown-host";
                ip = ip != null ? ip : "unknown-ip";
            }
        }

        this.info = new InstanceInfo(hostname, ip);
    }

    public InstanceInfo get() {
        return info;
    }

    private String fetchMetadata(HttpClient client, String token, String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://169.254.169.254/latest/meta-data/" + path))
                .timeout(Duration.ofMillis(500))
                .header("X-aws-ec2-metadata-token", token)
                .GET()
                .build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        return res.statusCode() == 200 ? res.body().trim() : null;
    }

    private String firstNonLoopbackIpv4() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface nif = interfaces.nextElement();
                if (!nif.isUp() || nif.isLoopback()) {
                    continue;
                }
                Enumeration<InetAddress> addrs = nif.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "127.0.0.1";
    }
}
