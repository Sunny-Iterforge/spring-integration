package com.example.springintegration.config;

import com.example.springintegration.service.CsvImportService;
import org.apache.sshd.sftp.client.SftpClient;
import org.apache.sshd.sftp.server.FileHandle;
import org.springframework.integration.core.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.file.remote.session.SessionFactory;
import org.springframework.integration.sftp.inbound.SftpInboundFileSynchronizer;
import org.springframework.integration.sftp.inbound.SftpInboundFileSynchronizingMessageSource;
import org.springframework.integration.sftp.session.DefaultSftpSessionFactory;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.integration.dsl.*;
import java.io.File;


@Configuration
@IntegrationComponentScan
public class SftpIntegrationConfig {

    @Bean
    public SessionFactory<SftpClient.DirEntry> sessionFactory(){
        DefaultSftpSessionFactory factory = new DefaultSftpSessionFactory();
        factory.setHost("localhost");
        factory.setPort(2222);
        factory.setUser("user");
        factory.setPassword("pass");
        factory.setAllowUnknownKeys(true);
        return  factory;
    }

    @Bean
    public SftpInboundFileSynchronizer sftpInboundFileSynchronizer(){
        SftpInboundFileSynchronizer synchronizer = new SftpInboundFileSynchronizer(sessionFactory());
        synchronizer.setDeleteRemoteFiles(true);
        synchronizer.setRemoteDirectory("/");
        return synchronizer;
    }

    @Bean
    public MessageSource<File> sftpMessageSource() {
        SftpInboundFileSynchronizingMessageSource source =
                new SftpInboundFileSynchronizingMessageSource(sftpInboundFileSynchronizer());
        source.setLocalDirectory(new File("downloaded"));
        source.setAutoCreateLocalDirectory(true);
        return source;
    }

    @Bean
    public MessageChannel fileInputChannel() {
        return new DirectChannel();
    }

//    @Bean
//    @ServiceActivator(inputChannel = "fileInputChannel")
//    public MessageHandler fileHandler() {
//        return message -> {
//            File file = (File) message.getPayload();
//            System.out.println("📂 New file received: " + file.getAbsolutePath());
//        };
//    }
    @Bean
    @ServiceActivator(inputChannel = "fileInputChannel")
    public MessageHandler fileHandler(CsvImportService csvImportService) {
        return message -> {
            File file = (File) message.getPayload();
            System.out.println("📂 New file received: " + file.getAbsolutePath());

            if (file.getName().endsWith(".csv")) {
                csvImportService.importCsv(file.toPath());
            } else {
                System.out.println("Skipping non-CSV file: " + file.getName());
            }
        };
    }

    @Bean
    public IntegrationFlow sftpInboundFlow(CsvImportService csvImportService) {
        return IntegrationFlow
                .from(sftpMessageSource(), e -> e.poller(Pollers.fixedDelay(5000))) // poll every 5 seconds
                .channel(fileInputChannel())
                .handle(fileHandler(csvImportService))
                .get();
    }

}
