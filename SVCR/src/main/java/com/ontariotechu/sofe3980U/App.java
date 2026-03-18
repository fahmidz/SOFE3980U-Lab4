package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

public class App 
{
    public static void main(String[] args)
    {
        String[] files = {"model_1.csv", "model_2.csv", "model_3.csv"};

        double bestMSE = Double.MAX_VALUE;
        double bestMAE = Double.MAX_VALUE;
        double bestMARE = Double.MAX_VALUE;

        String bestMSEModel = "";
        String bestMAEModel = "";
        String bestMAREModel = "";

        for (String filePath : files) {
            List<String[]> allData;

            try {
                FileReader filereader = new FileReader(filePath);
                CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
                allData = csvReader.readAll();
            } 
            catch (Exception e) {
                System.out.println("Error reading the CSV file: " + filePath);
                continue;
            }

            double sumSquaredError = 0;
            double sumAbsoluteError = 0;
            double sumRelativeAbsoluteError = 0;
            int n = allData.size();

            for (String[] row : allData) {
                double y_true = Double.parseDouble(row[0]);
                double y_predicted = Double.parseDouble(row[1]);

                double error = y_true - y_predicted;

                sumSquaredError += error * error;
                sumAbsoluteError += Math.abs(error);

                if (y_true != 0) {
                    sumRelativeAbsoluteError += Math.abs(error / y_true);
                }
            }

            double mse = sumSquaredError / n;
            double mae = sumAbsoluteError / n;
            double mare = sumRelativeAbsoluteError / n;

            System.out.println("Results for " + filePath + ":");
            System.out.println("MSE = " + mse);
            System.out.println("MAE = " + mae);
            System.out.println("MARE = " + mare);
            System.out.println();

            if (mse < bestMSE) {
                bestMSE = mse;
                bestMSEModel = filePath;
            }

            if (mae < bestMAE) {
                bestMAE = mae;
                bestMAEModel = filePath;
            }

            if (mare < bestMARE) {
                bestMARE = mare;
                bestMAREModel = filePath;
            }
        }

        System.out.println("Best model based on MSE: " + bestMSEModel);
        System.out.println("Best model based on MAE: " + bestMAEModel);
        System.out.println("Best model based on MARE: " + bestMAREModel);
    }
}