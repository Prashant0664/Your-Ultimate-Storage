package com.project.shared.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.glasnost.orika.MapperFacade;
import ma.glasnost.orika.impl.DefaultMapperFactory;
import org.springframework.beans.BeanUtils;

import java.util.Optional;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TransformationEngine {

    /**
     * Internal holders for lazy-loading thread-safe instances without synchronized blocks.
     */
    private static class MapperProvider {
        private static final MapperFacade STANDARD = new DefaultMapperFactory.Builder()
                .build()
                .getMapperFacade();

        private static final MapperFacade NON_NULL = new DefaultMapperFactory.Builder()
                .mapNulls(false)
                .build()
                .getMapperFacade();

        private static final DefaultMapperFactory FACTORY_BASE = new DefaultMapperFactory.Builder().build();
    }

    private static final ObjectMapper JSON_CONVERTER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * Core mapping function to convert one object type to another.
     */
    public static <D> D convertTo(Object source, Class<D> targetClazz) {
        try {
            return MapperProvider.STANDARD.map(source, targetClazz);
        } catch (Exception ex) {
            handleMappingFailure(source, targetClazz, ex);
            throw ex;
        }
    }

    /**
     * Merges data from source into an existing destination object.
     */
    public static <D> void merge(Object source, D destination) {
        try {
            MapperProvider.STANDARD.map(source, destination);
        } catch (Exception ex) {
            Class<?> destType = destination != null ? destination.getClass() : null;
            handleMappingFailure(source, destType, ex);
            throw ex;
        }
    }

    /**
     * Updates destination only with non-null properties from source.
     */
    public static <D> void patchNonNull(Object source, D destination) {
        try {
            MapperProvider.NON_NULL.map(source, destination);
        } catch (Exception ex) {
            Class<?> destType = destination != null ? destination.getClass() : null;
            handleMappingFailure(source, destType, ex);
            throw ex;
        }
    }

    /**
     * Shallow copy using Spring BeanUtils with exclusion list.
     */
    public static void transfer(Object source, Object target, String... ignoredFields) {
        BeanUtils.copyProperties(source, target, ignoredFields);
    }

    /**
     * Orika mapping while specifically excluding a single field.
     */
    public static <D> D convertExcluding(Object source, Class<D> targetClazz, String fieldName) {
        MapperProvider.FACTORY_BASE.classMap(source.getClass(), targetClazz)
                .exclude(fieldName)
                .byDefault()
                .register();
        return MapperProvider.FACTORY_BASE.getMapperFacade().map(source, targetClazz);
    }

    /**
     * Deep conversion using Jackson ObjectMapper.
     */
    public static <D> D jsonTransform(Object source, Class<D> targetClazz) {
        return JSON_CONVERTER.convertValue(source, targetClazz);
    }

    public static <D> D jsonTransform(Object source, TypeReference<D> typeRef) {
        return JSON_CONVERTER.convertValue(source, typeRef);
    }

    /**
     * Centralized diagnostic logging for mapping issues.
     */
    private static void handleMappingFailure(Object src, Class<?> dest, Exception e) {
        String srcName = Optional.ofNullable(src).map(s -> s.getClass().getName()).orElse("UnknownSource");
        String destName = Optional.ofNullable(dest).map(Class::getName).orElse("UnknownDest");
        
        String contextData;
        try {
            contextData = JSON_CONVERTER.writeValueAsString(src);
        } catch (Exception ignore) {
            contextData = "[Serialization Failed]";
        }

        log.error("Mapping Error | From: {} | To: {} | Thread: {} | ID: {} | Data: {}",
                srcName, destName, Thread.currentThread().getName(), 
                MapperProvider.STANDARD.hashCode(), contextData, e);
    }
}