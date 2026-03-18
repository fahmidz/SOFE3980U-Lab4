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

        double bestBCE = Double.MAX_VALUE;
        double bestAccuracy = -1;
        double bestPrecision = -1;
        double bestRecall = -1;
        double bestF1 = -1;
        double bestAUC = -1;

        String bestBCEModel = "";
        String bestAccuracyModel = "";
        String bestPrecisionModel = "";
        String bestRecallModel = "";
        String bestF1Model = "";
        String bestAUCModel = "";

        for (String filePath : files) {
            List<String[]> allData;

            try {
                FileReader filereader = new FileReader(filePath);
                CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
                allData = csvReader.readAll();
            } catch (Exception e) {
                System.out.println("Error reading the CSV file: " + filePath);
                continue;
            }

            int TP = 0;
            int TN = 0;
            int FP = 0;
            int FN = 0;

            double bceSum = 0.0;
            int n = allData.size();

            for (String[] row : allData) {
                int yTrue = Integer.parseInt(row[0]);
                double yPredProb = Double.parseDouble(row[1]);

                if (yPredProb == 0) yPredProb = 1e-15;
                if (yPredProb == 1) yPredProb = 1 - 1e-15;

                bceSum += -(yTrue * Math.log(yPredProb) + (1 - yTrue) * Math.log(1 - yPredProb));

                int yPredClass;
                if (yPredProb >= 0.5) {
                    yPredClass = 1;
                } else {
                    yPredClass = 0;
                }

                if (yTrue == 1 && yPredClass == 1) {
                    TP++;
                } else if (yTrue == 0 && yPredClass == 0) {
                    TN++;
                } else if (yTrue == 0 && yPredClass == 1) {
                    FP++;
                } else if (yTrue == 1 && yPredClass == 0) {
                    FN++;
                }
            }

            double bce = bceSum / n;
            double accuracy = (double) (TP + TN) / n;
            double precision;
            double recall;
            double f1;

            if (TP + FP == 0) {
                precision = 0;
            } else {
                precision = (double) TP / (TP + FP);
            }

            if (TP + FN == 0) {
                recall = 0;
            } else {
                recall = (double) TP / (TP + FN);
            }

            if (precision + recall == 0) {
                f1 = 0;
            } else {
                f1 = 2 * precision * recall / (precision + recall);
            }

            double auc = calculateAUC(allData);

            System.out.println("Results for " + filePath + ":");
            System.out.println("BCE = " + bce);
            System.out.println("Confusion Matrix:");
            System.out.println("TP = " + TP + ", FP = " + FP);
            System.out.println("FN = " + FN + ", TN = " + TN);
            System.out.println("Accuracy = " + accuracy);
            System.out.println("Precision = " + precision);
            System.out.println("Recall = " + recall);
            System.out.println("F1 Score = " + f1);
            System.out.println("AUC-ROC = " + auc);
            System.out.println();

            if (bce < bestBCE) {
                bestBCE = bce;
                bestBCEModel = filePath;
            }
            if (accuracy > bestAccuracy) {
                bestAccuracy = accuracy;
                bestAccuracyModel = filePath;
            }
            if (precision > bestPrecision) {
                bestPrecision = precision;
                bestPrecisionModel = filePath;
            }
            if (recall > bestRecall) {
                bestRecall = recall;
                bestRecallModel = filePath;
            }
            if (f1 > bestF1) {
                bestF1 = f1;
                bestF1Model = filePath;
            }
            if (auc > bestAUC) {
                bestAUC = auc;
                bestAUCModel = filePath;
            }
        }

        System.out.println("Best model based on BCE: " + bestBCEModel);
        System.out.println("Best model based on Accuracy: " + bestAccuracyModel);
        System.out.println("Best model based on Precision: " + bestPrecisionModel);
        System.out.println("Best model based on Recall: " + bestRecallModel);
        System.out.println("Best model based on F1 Score: " + bestF1Model);
        System.out.println("Best model based on AUC-ROC: " + bestAUCModel);
    }

    public static double calculateAUC(List<String[]> allData) {
        int positiveCount = 0;
        int negativeCount = 0;
        double score = 0.0;

        for (String[] row1 : allData) {
            int yTrue1 = Integer.parseInt(row1[0]);
            double yPred1 = Double.parseDouble(row1[1]);

            if (yTrue1 == 1) {
                positiveCount++;

                for (String[] row2 : allData) {
                    int yTrue2 = Integer.parseInt(row2[0]);
                    double yPred2 = Double.parseDouble(row2[1]);

                    if (yTrue2 == 0) {
                        if (positiveCount == 1) {
                            negativeCount++;
                        }

                        if (yPred1 > yPred2) {
                            score += 1;
                        } else if (yPred1 == yPred2) {
                            score += 0.5;
                        }
                    }
                }
            }
        }

        if (positiveCount == 0 || negativeCount == 0) {
            return 0;
        }

        return score / (positiveCount * negativeCount);
    }
}