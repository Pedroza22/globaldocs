package com.globaldocs.abstractfactory;

import com.globaldocs.model.Country;
import com.globaldocs.exceptions.ProcessingException;
import java.util.HashMap;
import java.util.Map;

/**
 * Proveedor de factories para diferentes países
 * Implementa el patrón Abstract Factory para la creación de componentes específicos por país
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class CountryFactoryProvider {
    
    private static final Map<Country, CountryFactory> FACTORY_REGISTRY = new HashMap<>();
    
    // Registro estático de factories disponibles
    static {
        // Registrar factory para Colombia
        ColombiaFactory colombiaFactory = new ColombiaFactory();
        FACTORY_REGISTRY.put(Country.COLOMBIA, colombiaFactory);
        
        // Aquí se pueden registrar factories para otros países
        // FACTORY_REGISTRY.put(Country.MEXICO, new MexicoFactory());
        // FACTORY_REGISTRY.put(Country.ARGENTINA, new ArgentinaFactory());
        // FACTORY_REGISTRY.put(Country.CHILE, new ChileFactory());
    }
    
    /**
     * Obtiene la factory apropiada para el país especificado
     * 
     * @param country País para el cual se necesita la factory
     * @return CountryFactory apropiada para el país
     * @throws ProcessingException Si no hay factory disponible para el país
     */
    public static CountryFactory getFactory(Country country) throws ProcessingException {
        if (country == null) {
            throw new ProcessingException("El país no puede ser nulo");
        }
        
        CountryFactory factory = FACTORY_REGISTRY.get(country);
        if (factory == null) {
            throw new ProcessingException(
                String.format("No hay factory disponible para el país: %s. Países soportados: %s", 
                    country.getName(), getSupportedCountries()));
        }
        
        return factory;
    }
    
    /**
     * Verifica si hay una factory disponible para el país especificado
     * 
     * @param country País a verificar
     * @return true si hay factory disponible, false en caso contrario
     */
    public static boolean hasFactory(Country country) {
        return country != null && FACTORY_REGISTRY.containsKey(country);
    }
    
    /**
     * Obtiene todos los países soportados
     * 
     * @return Array de países soportados
     */
    public static Country[] getSupportedCountries() {
        return FACTORY_REGISTRY.keySet().toArray(new Country[0]);
    }
    
    /**
     * Obtiene información sobre las factories registradas
     * 
     * @return Map con información de cada factory
     */
    public static Map<String, String> getFactoryInfo() {
        Map<String, String> factoryInfo = new HashMap<>();
        
        FACTORY_REGISTRY.forEach((country, factory) -> {
            String key = country.getName();
            String value = String.format("%s v%s - Autoridad: %s - Complejidad: %d", 
                factory.getFactoryName(), 
                factory.getVersion(),
                factory.getTaxAuthority(),
                factory.getValidationComplexity());
            factoryInfo.put(key, value);
        });
        
        return factoryInfo;
    }
    
    /**
     * Registra una nueva factory para un país
     * 
     * @param country País para el cual registrar la factory
     * @param factory Factory a registrar
     */
    public static void registerFactory(Country country, CountryFactory factory) {
        if (country == null) {
            throw new IllegalArgumentException("El país no puede ser nulo");
        }
        
        if (factory == null) {
            throw new IllegalArgumentException("La factory no puede ser nula");
        }
        
        if (!factory.canHandle(country)) {
            throw new IllegalArgumentException(
                String.format("La factory %s no puede manejar el país %s", 
                    factory.getFactoryName(), country.getName()));
        }
        
        FACTORY_REGISTRY.put(country, factory);
    }
    
    /**
     * Desregistra una factory para un país
     * 
     * @param country País para el cual desregistrar la factory
     */
    public static void unregisterFactory(Country country) {
        if (country != null) {
            FACTORY_REGISTRY.remove(country);
        }
    }
    
    /**
     * Obtiene estadísticas de las factories registradas
     * 
     * @return String con estadísticas
     */
    public static String getStatistics() {
        int totalFactories = FACTORY_REGISTRY.size();
        int totalCountries = Country.values().length;
        int coveragePercentage = (totalFactories * 100) / totalCountries;
        
        StringBuilder stats = new StringBuilder();
        stats.append("=== Estadísticas de CountryFactoryProvider ===\n");
        stats.append("Total factories registradas: ").append(totalFactories).append("\n");
        stats.append("Total países disponibles: ").append(totalCountries).append("\n");
        stats.append("Cobertura: ").append(coveragePercentage).append("%\n");
        stats.append("Países soportados: ");
        
        String[] countryNames = FACTORY_REGISTRY.keySet().stream()
            .map(Country::getName)
            .toArray(String[]::new);
        stats.append(String.join(", ", countryNames)).append("\n");
        
        return stats.toString();
    }
    
    /**
     * Obtiene información detallada de una factory específica
     * 
     * @param country País para el cual obtener información
     * @return String con información detallada
     * @throws ProcessingException Si no hay factory disponible para el país
     */
    public static String getFactoryDetails(Country country) throws ProcessingException {
        CountryFactory factory = getFactory(country);
        
        StringBuilder details = new StringBuilder();
        details.append("=== Información Detallada de Factory ===\n");
        details.append("País: ").append(country.getName()).append("\n");
        details.append("Factory: ").append(factory.getFactoryName()).append("\n");
        details.append("Versión: ").append(factory.getVersion()).append("\n");
        details.append("Autoridad Tributaria: ").append(factory.getTaxAuthority()).append("\n");
        details.append("Moneda: ").append(factory.getCurrency()).append("\n");
        details.append("Complejidad de Validación: ").append(factory.getValidationComplexity()).append("/5\n");
        details.append("Validación Especial: ").append(factory.requiresSpecialValidation() ? "Sí" : "No").append("\n");
        details.append("Regulaciones: ").append(factory.getRegulationInfo()).append("\n");
        details.append("Tipos de Documentos Soportados: ").append(String.join(", ", factory.getSupportedDocumentTypes())).append("\n");
        
        return details.toString();
    }
    
    /**
     * Limpia el registro de factories (útil para testing)
     */
    public static void clearRegistry() {
        FACTORY_REGISTRY.clear();
    }
    
    /**
     * Reinicializa el registro con las factories por defecto
     */
    public static void resetToDefaults() {
        clearRegistry();
        
        // Re-registrar factories por defecto
        ColombiaFactory colombiaFactory = new ColombiaFactory();
        FACTORY_REGISTRY.put(Country.COLOMBIA, colombiaFactory);
    }
}
