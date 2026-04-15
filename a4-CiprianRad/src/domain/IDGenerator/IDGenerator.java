package domain.IDGenerator;

import repository.exceptions.NegativeIdException;

import java.io.*;
import java.util.Scanner;

public class IDGenerator {

    public String filepath;

    public IDGenerator(String filepath) {
        this.filepath = filepath;
    }

    public String getFilepath() {
        return filepath;
    }



    public int ReadFile(){
        File file = new File(this.getFilepath());
        try (Scanner sc = new Scanner(new FileReader(file))) {
            if (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                int current = Integer.parseInt(line);
                if (current < 0)
                {
                    throw new NegativeIdException("Negative ID in file.");
                }
                return current;
            } else {
                System.err.println("File empty. Starting ID from 100.");
                return 100;
            }
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid number in file. Resetting to 100.");
        } catch (NegativeIdException e) {
            System.err.println("Negative id in file. Resetting to 100");
        }
        return 100;
    }

    public void WriteFile(int current) {
        File file = new File(this.getFilepath());
        try (FileWriter fw = new FileWriter(file, false)) {
            fw.write(String.valueOf(current));
            fw.flush();
        }
        catch (FileNotFoundException e) {
            System.err.println("File not found: " + e.getMessage());
        }
        catch (IOException e) {
            System.err.println("Error writing file: " + e.getMessage());
        }
    }
}
