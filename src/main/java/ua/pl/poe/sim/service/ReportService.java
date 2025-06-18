package ua.pl.poe.sim.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class ReportService {

    @Value("${jboss.server.data.dir}")
    private String jbossServerDataDir;

    public Resource downloadFile(String fileName) {
        File dir = new File(jbossServerDataDir + "/download/" + fileName);
        try {
            if (dir.exists()) {
                return new UrlResource(dir.toURI());
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
        return null;
    }
}
