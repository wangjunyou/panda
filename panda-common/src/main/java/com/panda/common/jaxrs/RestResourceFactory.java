package com.panda.common.jaxrs;

import com.google.inject.Provider;
import org.jboss.resteasy.spi.*;

import java.util.concurrent.CompletionStage;

public class RestResourceFactory implements ResourceFactory {

    private final Provider<?> provider;
    private final Class<?> scannableClass;
    private PropertyInjector propertyInjector;

    public RestResourceFactory(final Class<?> scannableClass, final Provider<?> provider) {
        this.scannableClass = scannableClass;
        this.provider = provider;
    }

    @Override
    public Class<?> getScannableClass() {
        return scannableClass;
    }

    @Override
    public void registered(ResteasyProviderFactory factory) {
        this.propertyInjector = factory.getInjectorFactory().createPropertyInjector(scannableClass, factory);
    }

    @Override
    public Object createResource(HttpRequest request, HttpResponse response, ResteasyProviderFactory factory) {
        final Object obj = provider.get();
        CompletionStage<Void> propertyStage = propertyInjector.inject(request, response, obj, true);
        return propertyStage == null ? obj
                : propertyStage
                .thenApply(v -> obj);
    }

    @Override
    public void requestFinished(HttpRequest request, HttpResponse response, Object resource) {

    }

    @Override
    public void unregistered() {

    }
}
