//package com.areainsider.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
//import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
//import software.amazon.awssdk.regions.Region;
//import software.amazon.awssdk.services.s3.S3Client;
//
//@Configuration
//public class S3Config {
//
//    @Value("${aws.access.key.id:not-configured}")
//    private String accessKeyId;
//
//    @Value("${aws.secret.access.key:not-configured}")
//    private String secretAccessKey;
//
//    @Value("${aws.s3.region:ap-south-1}")
//    private String region;
//
//    @Bean
//    public S3Client s3Client() {
//        // Return a mock/placeholder S3Client since we're not using S3
//        // This prevents the app from crashing when S3 is not configured
//
//        if ("not-configured".equals(accessKeyId)) {
//            // Return null or a mock - GcpStorageService now uses local storage
//            return null;
//        }
//
//        AwsBasicCredentials credentials = AwsBasicCredentials.create(
//                accessKeyId,
//                secretAccessKey
//        );
//
//        return S3Client.builder()
//                .region(Region.of(region))
//                .credentialsProvider(StaticCredentialsProvider.create(credentials))
//                .build();
//    }
//}