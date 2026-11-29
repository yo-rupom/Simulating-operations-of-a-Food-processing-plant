package com.pranfoods.plant.util;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * Simple helper for reading, appending, and rewriting binary (.bin) files
 * using ObjectInputStream and ObjectOutputStream.
 */
public class BinaryFileHelper {

    public static final String DATA_DIR = "data";

    private static File getDataFile(String fileName) {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, fileName);
    }

    /**
     * Reads all objects of type T from a binary file into an ArrayList.
     * Returns an empty list if the file is missing or empty.
     */
    @SuppressWarnings("unchecked")
    public static <T> ArrayList<T> readList(String fileName) {
        ArrayList<T> list = new ArrayList<T>();
        File file = getDataFile(fileName);
        if (!file.exists() || file.length() == 0) {
            return list;
        }

        ObjectInputStream ois = null;
        try {
            ois = new ObjectInputStream(new FileInputStream(file));
            while (true) {
                T obj = (T) ois.readObject();
                list.add(obj);
            }
        } catch (EOFException e) {
            // Normal end of file reached
        } catch (FileNotFoundException e) {
            // File not found; return empty list
        } catch (IOException e) {
            System.out.println("Error reading " + fileName + ": " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Class mismatch reading " + fileName + ": " + e.getMessage());
        } finally {
            if (ois != null) {
                try {
                    ois.close();
                } catch (IOException e) {
                    System.out.println("Error closing stream for " + fileName);
                }
            }
        }
        return list;
    }

    /**
     * Checks whether a binary file exists and is readable with at least one record.
     */
    public static boolean fileHasData(String fileName) {
        File file = getDataFile(fileName);
        return file.exists() && file.length() > 0;
    }

    /**
     * Appends a single object to a binary file using AppendableObjectOutputStream
     * if the file already has data, or a fresh ObjectOutputStream otherwise.
     */
    public static <T> boolean appendObject(String fileName, T obj) {
        File file = getDataFile(fileName);
        boolean append = file.exists() && file.length() > 0;
        ObjectOutputStream oos = null;
        try {
            if (append) {
                oos = new AppendableObjectOutputStream(new FileOutputStream(file, true));
            } else {
                oos = new ObjectOutputStream(new FileOutputStream(file));
            }
            oos.writeObject(obj);
            return true;
        } catch (IOException e) {
            System.out.println("Error appending to " + fileName + ": " + e.getMessage());
            return false;
        } finally {
            if (oos != null) {
                try {
                    oos.close();
                } catch (IOException e) {
                    System.out.println("Error closing stream for " + fileName);
                }
            }
        }
    }

    /**
     * Overwrites a binary file with every element in the given ArrayList.
     */
    public static <T> boolean writeList(String fileName, ArrayList<T> list) {
        File file = getDataFile(fileName);
        ObjectOutputStream oos = null;
        try {
            oos = new ObjectOutputStream(new FileOutputStream(file));
            for (T item : list) {
                oos.writeObject(item);
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error writing " + fileName + ": " + e.getMessage());
            return false;
        } finally {
            if (oos != null) {
                try {
                    oos.close();
                } catch (IOException e) {
                    System.out.println("Error closing stream for " + fileName);
                }
            }
        }
    }

    /**
     * Generates a formatted ID such as MR-001 from a prefix and list size.
     */
    public static String generateId(String prefix, int number) {
        if (number < 10) {
            return prefix + "-00" + number;
        } else if (number < 100) {
            return prefix + "-0" + number;
        } else {
            return prefix + "-" + number;
        }
    }
}
