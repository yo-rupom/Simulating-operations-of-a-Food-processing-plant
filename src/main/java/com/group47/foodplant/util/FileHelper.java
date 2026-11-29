package com.group47.foodplant.util;
import java.io.*;
import java.util.ArrayList;
public class FileHelper {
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
            }
        }
        return list;
    }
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
            }
        }
        return success;
    }
}
