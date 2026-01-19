/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package osrmAPI;

import java.util.Set;

/**
 *
 * @author young
 */
@javax.ws.rs.ApplicationPath("webresources")
public class ApplicationConfig extends javax.ws.rs.core.Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new java.util.HashSet<>();
        resources.add(orchestrator.OrchestratorService.class);
        
        // Add Jackson Provider if you are using it
        try {
            resources.add(Class.forName("com.fasterxml.jackson.jaxrs.json.JacksonJaxbJsonProvider"));
        } catch (ClassNotFoundException ex) {
            // Ignore if not found, but it helps debug
            System.out.println("Warning: Jackson Provider not found in classpath");
        }
        
        return resources;
    }

    /**
     * Do not modify addRestResourceClasses() method.
     * It is automatically populated with
     * all resources defined in the project.
     * If required, comment out calling this method in getClasses().
     */
    private void addRestResourceClasses(Set<Class<?>> resources) {
        resources.add(orchestrator.OrchestratorService.class);
    }
    
}
