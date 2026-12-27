package net.eribyte.crud.drawing;

import jakarta.annotation.PreDestroy;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.time.Duration;
import java.util.stream.Stream;


@Log4j2
@Component
public class DrawingStorage {

    private final String bucket;
    private final S3Client client;

    public DrawingStorage(@Value("${drawings.bucket.name:}") String bucket,
                          @Value("${drawings.bucket.region:}") String region,
                          @Value("${drawings.bucket.access-key:}") String accessKey,
                          @Value("${drawings.bucket.secret-key:}") String secretKey){
        this.bucket = bucket;

        if(Stream.of(bucket, region, accessKey, secretKey).anyMatch(String::isBlank)){
            log.warn("The drawings bucket is not configured, drawings can't be saved");
            this.client = null;
            return;
        }

        this.client = S3Client.builder()
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .overrideConfiguration(config -> config.apiCallTimeout(Duration.ofSeconds(15)))
                .build();
    }

    public void save(String drawingId, byte[] png){
        if(client == null){
            throw new IllegalStateException("The drawings bucket is not configured");
        }

        client.putObject(request -> request
                        .bucket(bucket)
                        .key("drawings/" + drawingId + ".png")
                        .contentType("image/png"),
                RequestBody.fromBytes(png));
    }

    @PreDestroy
    public void close(){
        if(client != null){
            client.close();
        }
    }
}
