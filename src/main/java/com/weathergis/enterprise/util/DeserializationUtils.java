package com.weathergis.enterprise.util;

import org.apache.commons.collections.functors.InvokerTransformer;
import org.apache.commons.collections.map.TransformedMap;

import java.io.*;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Deserialization Utilities
 *
 * CRITICAL VULNERABILITIES:
 * - Insecure deserialization (RCE vulnerability)
 * - Uses vulnerable commons-collections 3.2.1
 * - No validation of deserialized objects
 * - Deserializes untrusted data
 * - InvokerTransformer gadget chain available
 */
@SuppressWarnings("deprecation")
public class DeserializationUtils {

    /**
     * CRITICAL: Insecure deserialization - Remote Code Execution!
     * Using commons-collections 3.2.1 with known gadget chains
     */
    public static Object deserialize(byte[] data) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bis = new ByteArrayInputStream(data);
        ObjectInputStream ois = new ObjectInputStream(bis);

        // CRITICAL: Deserializes untrusted data without validation!
        // Attacker can use InvokerTransformer gadget chain for RCE
        return ois.readObject();
    }

    /**
     * CRITICAL: Deserialize from Base64 string
     */
    public static Object deserializeFromString(String base64Data) throws Exception {
        byte[] data = Base64.getDecoder().decode(base64Data);
        return deserialize(data);
    }

    /**
     * CRITICAL: Deserialize from user input
     */
    public static Object deserializeUserInput(String serializedObject) throws Exception {
        // VULNERABLE: Deserializes user-controlled data!
        return deserializeFromString(serializedObject);
    }

    /**
     * Serialize object - can be used to create malicious payloads
     */
    public static byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);

        oos.writeObject(obj);
        oos.flush();

        return bos.toByteArray();
    }

    /**
     * Serialize to Base64 string
     */
    public static String serializeToString(Object obj) throws IOException {
        byte[] data = serialize(obj);
        return Base64.getEncoder().encodeToString(data);
    }

    /**
     * VULNERABLE: Using InvokerTransformer from commons-collections
     * This is part of the gadget chain for RCE attacks
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> createTransformedMap(Map<String, Object> input) {
        // VULNERABLE: InvokerTransformer can execute arbitrary methods!
        InvokerTransformer transformer = new InvokerTransformer(
                "exec",
                new Class[]{String.class},
                new Object[]{"calc.exe"}  // Example payload
        );

        // Creates a map that applies transformer on modifications
        return TransformedMap.decorate(input, null, transformer);
    }

    /**
     * Load serialized session from file
     */
    public static Object loadSession(String filePath) throws Exception {
        FileInputStream fis = new FileInputStream(filePath);
        ObjectInputStream ois = new ObjectInputStream(fis);

        // VULNERABLE: Deserializes from file without validation
        Object session = ois.readObject();

        ois.close();
        return session;
    }

    /**
     * Save session to file
     */
    public static void saveSession(String filePath, Object session) throws Exception {
        FileOutputStream fos = new FileOutputStream(filePath);
        ObjectOutputStream oos = new ObjectOutputStream(fos);

        oos.writeObject(session);
        oos.close();
    }

    /**
     * Deep clone using serialization - inefficient and dangerous
     */
    public static Object deepClone(Object obj) throws Exception {
        // ANTI-PATTERN: Using serialization for cloning
        byte[] data = serialize(obj);
        return deserialize(data);
    }

    /**
     * VULNERABLE: Read object from network socket
     */
    public static Object readFromNetwork(InputStream networkStream) throws Exception {
        ObjectInputStream ois = new ObjectInputStream(networkStream);

        // CRITICAL: Deserializing data from network without validation!
        return ois.readObject();
    }
}
