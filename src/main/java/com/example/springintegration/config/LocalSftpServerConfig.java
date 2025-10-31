package com.example.springintegration.config;


import org.apache.sshd.common.file.virtualfs.VirtualFileSystemFactory;
import org.apache.sshd.server.SshServer;
import org.apache.sshd.server.auth.AsyncAuthException;
import org.apache.sshd.server.auth.password.PasswordAuthenticator;
import org.apache.sshd.server.auth.password.PasswordChangeRequiredException;
import org.apache.sshd.server.keyprovider.SimpleGeneratorHostKeyProvider;
import org.apache.sshd.server.session.ServerSession;
import org.apache.sshd.sftp.server.SftpSubsystemFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Paths;
import java.util.Collections;

@Configuration
public class LocalSftpServerConfig {

    @Bean
    public SshServer sshServer() {
        SshServer sshServer = SshServer.setUpDefaultServer();
        sshServer.setPort(2222);
        sshServer.setKeyPairProvider(new SimpleGeneratorHostKeyProvider(Paths.get("hostkey.ser")));
        sshServer.setPasswordAuthenticator((username, password, session) -> "user".equals(username) && "pass".equals(password));
        sshServer.setSubsystemFactories(Collections.singletonList(new SftpSubsystemFactory()));
        sshServer.setFileSystemFactory(new VirtualFileSystemFactory(Paths.get("C:/Users/USER/Downloads/spring-integration/sftp-root")));

        try {
            sshServer.start();
            System.out.println("SFTP Server Started on port 2222..");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return sshServer;
    }

}
