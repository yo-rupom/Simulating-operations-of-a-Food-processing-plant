package com.group47.foodplant.util;

import java.io.*;
import java.util.ArrayList;

/**
 * FileHelper handles reading and writing lists of Serializable objects
 * to and from binary (.bin) files using ObjectInputStream and ObjectOutputStream.
 * Standard IUB CSE213 textbook approach.
 */
public class FileHelper {

    /**
     * Reads an ArrayList of objects from the specified binary file.
     * Returns an empty list if the file is missing or empty.
     */
    @SuppressWarnings("unchecked")
    public static <T> ArrayList<T> readList(String fileName) {
        ArrayList<T> list = new ArrayList<T>();
        File file = new File(fileName);

        if (!file.exists() || file.length() == 0) {
            return list;
        }

        FileInputStream fis = null;
        ObjectInputStream ois = null;
        try {
            fis = new FileInputStream(file);
            ois = new ObjectInputStream(fis);
            Object obj = ois.readObject();
            if (obj instanceof ArrayList) {
                list = (ArrayList<T>) obj;
            }
        } catch (EOFException e) {
            // Reached end of file normally
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + fileName);
        } catch (IOException e) {
            System.err.println("IOException reading " + fileName + ": " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Class not found reading " + fileName + ": " + e.getMessage());
        } finally {
            try {
                if (ois != null) ois.close();
                if (fis != null) fis.close();
            } catch (IOException e) {
                // Ignore close errors
            }
        }
        return list;
    }

    /**
     * Writes an entire ArrayList of objects to the specified binary file.
     * Overwrites any existing file.
     */
    public static <T> boolean writeList(String fileName, ArrayList<T> list) {
        File file = new File(fileName);
        FileOutputStream fos = null;
        ObjectOutputStream oos = null;
        boolean success = false;

        try {
            fos = new FileOutputStream(file);
            oos = new ObjectOutputStream(fos);
            oos.writeObject(list);
            oos.flush();
            success = true;
        } catch (IOException e) {
            System.err.println("IOException writing to " + fileName + ": " + e.getMessage());
            success = false;
        } finally {
            try {
                if (oos != null) oos.close();
                if (fos != null) fos.close();
            } catch (IOException e) {
                // Ignore close errors
            }
        }
        return success;
    }
}
