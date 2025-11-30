package org.springframework.beans;

/**
 * Shim minimal que expone org.springframework.beans.BeanUtils.copyProperties(source, target)
 * delegando a org.apache.commons.beanutils.BeanUtils.copyProperties(target, source).
 * Esto evita añadir la dependencia completa de Spring en este proyecto.
 */
public class BeanUtils {
    public static void copyProperties(Object source, Object target) {
        try {
            org.apache.commons.beanutils.BeanUtils.copyProperties(target, source);
        } catch (Exception e) {
            throw new RuntimeException("Error copying properties", e);
        }
    }

    /**
     * Sobrecarga que permite ignorar propiedades al copiar (similar a Spring BeanUtils).
     */
    public static void copyProperties(Object source, Object target, String... ignoreProperties) {
        try {
            java.util.Set<String> ignore = new java.util.HashSet<>();
            if (ignoreProperties != null) {
                for (String s : ignoreProperties) {
                    if (s != null) ignore.add(s);
                }
            }
            java.beans.PropertyDescriptor[] pds = org.apache.commons.beanutils.PropertyUtils.getPropertyDescriptors(source);
            for (java.beans.PropertyDescriptor pd : pds) {
                String name = pd.getName();
                if ("class".equals(name) || ignore.contains(name)) continue;
                if (org.apache.commons.beanutils.PropertyUtils.isReadable(source, name)
                        && org.apache.commons.beanutils.PropertyUtils.isWriteable(target, name)) {
                    Object value = org.apache.commons.beanutils.PropertyUtils.getSimpleProperty(source, name);
                    org.apache.commons.beanutils.PropertyUtils.setSimpleProperty(target, name, value);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error copying properties with ignores", e);
        }
    }
}
