package com.panda.common.jaxrs;

import com.google.inject.Binding;
import com.google.inject.Injector;
import com.google.inject.Key;
import jakarta.inject.Inject;
import jakarta.servlet.ServletContextEvent;
import jakarta.ws.rs.ext.Provider;
import org.jboss.resteasy.plugins.server.servlet.ResteasyBootstrap;
import org.jboss.resteasy.spi.Registry;
import org.jboss.resteasy.spi.ResteasyProviderFactory;
import org.jboss.resteasy.util.GetRestful;

import java.util.Map;

public class RestServletContextListener extends ResteasyBootstrap {

    @Inject
    private Injector injector;

    public RestServletContextListener(Injector injector) {
        this.injector = injector;
    }

    public RestServletContextListener() {
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        super.contextInitialized(event);
        Registry registry = deployment.getRegistry();
        ResteasyProviderFactory providerFactory = deployment.getProviderFactory();
        Map<Key<?>, Binding<?>> bindings = injector.getAllBindings();
        bindings.forEach((k,v) -> {
            Class<?> kClass = k.getTypeLiteral().getRawType();
            if(kClass !=null) {
                if (GetRestful.isRootResource(kClass)) {
                    RestResourceFactory factory = new RestResourceFactory(kClass, v.getProvider());
                    registry.addResourceFactory(factory);
                } else if (kClass.isAnnotationPresent(Provider.class)) {
                    providerFactory.registerProviderInstance(v.getProvider().get());
                }
            }
        });
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        super.contextDestroyed(event);
    }
}
