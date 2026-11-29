package com.example.dummytest1.ashfak.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * Utility class for reading and writing ArrayLists to binary (.bin) files
 * using ObjectInputStream and ObjectOutputStream.
 */
public class FileHelper {
    private static final String DATA_DIR = "data";

    private static File getDataFile(String fileName) {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, fileName);
    }

    public static <T> boolean writeList(String fileName, ArrayList<T> list) {
        FileOutputStream fos = null;
        ObjectOutputStream oos = null;
        try {
            File file = getDataFile(fileName);
            fos = new FileOutputStream(file);
            oos = new ObjectOutputStream(fos);
            oos.writeObject(list);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (oos != null) {
                    oos.close();
                }
                if (fos != null) {
                    fos.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> ArrayList<T> readList(String fileName) {
        File file = getDataFile(fileName);
        if (!file.exists()) {
            return new ArrayList<T>();
        }
        FileInputStream fis = null;
        ObjectInputStream ois = null;
        try {
            fis = new FileInputStream(file);
            ois = new ObjectInputStream(fis);
            return (ArrayList<T>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<T>();
        } finally {
            try {
                if (ois != null) {
                    ois.close();
                }
                if (fis != null) {
                    fis.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean fileExists(String fileName) {
        return getDataFile(fileName).exists();
    }
}
