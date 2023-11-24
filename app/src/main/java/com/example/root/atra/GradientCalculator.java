package com.example.root.atra;

import java.util.Vector;


public class GradientCalculator {

	public double[][] gradientX; 
	public double[][] gradientY; 
	int r, g, b; 

	
	public void calculateGradientFromImage(int pixelmap[][], int ih, int iw) {

		gradientX = new double[ih][iw];
		gradientY = new double[ih][iw];

		int[] row = new int[ih];
		int[] column = new int[iw];

		for (int i = 0; i < ih; ++i) {
			row[i] = i + 1;
		}

		for (int i = 0; i < iw; ++i) {
			column[i] = i + 1;
		}

		double t1, t2, t3;
		if (ih > 1) {
			
			for (int j = 0; j < iw; ++j) {
				extractRGB(pixelmap, 1, j);
				int r2 = r;
				int g2 = g;
				int b2 = b;

				extractRGB(pixelmap, 0, j);
				int r1 = r;
				int g1 = g;
				int b1 = b;

				t1 = (double) (r2 - r1) / (row[1] - row[0]);
				t2 = (double) (g2 - g1) / (row[1] - row[0]);
				t3 = (double) (b2 - b1) / (row[1] - row[0]);
				gradientX[0][j] = -(t1 + t2 + t3) / (3.0 * 255.0);

				extractRGB(pixelmap, ih - 1, j);
				int rn = r;
				int gn = g;
				int bn = b;

				extractRGB(pixelmap, ih - 2, j);
				int rn1 = r;
				int gn1 = g;
				int bn1 = b;

				t1 = (double) (rn - rn1) / (row[ih - 1] - row[ih - 2]);
				t2 = (double) (gn - gn1) / (row[ih - 1] - row[ih - 2]);
				t3 = (double) (bn - bn1) / (row[ih - 1] - row[ih - 2]);
				gradientX[ih - 1][j] = -(t1 + t2 + t3) / (3.0 * 255.0);
			}
		}

		if (ih > 2) {
			
			for (int i = 1; i < ih - 1; ++i) {
				for (int j = 0; j < iw; ++j) {
					extractRGB(pixelmap, i + 1, j);
					int r2 = r;
					int g2 = g;
					int b2 = b;

					extractRGB(pixelmap, i - 1, j);
					int r1 = r;
					int g1 = g;
					int b1 = b;

					t1 = (double) (r2 - r1) / (row[i + 1] - row[i - 1]);
					t2 = (double) (g2 - g1) / (row[i + 1] - row[i - 1]);
					t3 = (double) (b2 - b1) / (row[i + 1] - row[i - 1]);
					gradientX[i][j] = -(t1 + t2 + t3) / (3.0 * 255.0);
				}
			}
		}

		if (iw > 1) {
			
			for (int j = 0; j < ih; ++j) {
				extractRGB(pixelmap, j, 1);
				int r2 = r;
				int g2 = g;
				int b2 = b;

				extractRGB(pixelmap, j, 0);
				int r1 = r;
				int g1 = g;
				int b1 = b;

				t1 = (double) (r2 - r1) / (column[1] - column[0]);
				t2 = (double) (g2 - g1) / (column[1] - column[0]);
				t3 = (double) (b2 - b1) / (column[1] - column[0]);
				gradientY[j][0] = (t1 + t2 + t3) / (3.0 * 255.0);

				extractRGB(pixelmap, j, iw - 1);
				int rn = r;
				int gn = g;
				int bn = b;

				extractRGB(pixelmap, j, iw - 2);
				int rn1 = r;
				int gn1 = g;
				int bn1 = b;

				t1 = (double) (rn - rn1) / (column[iw - 1] - column[iw - 2]);
				t2 = (double) (gn - gn1) / (column[iw - 1] - column[iw - 2]);
				t3 = (double) (bn - bn1) / (column[iw - 1] - column[iw - 2]);
				gradientY[j][iw - 1] = (t1 + t2 + t3) / (3.0 * 255.0);
			}
		}

		if (iw > 2) {
			
			for (int i = 0; i < ih; ++i) {
				for (int j = 1; j < iw - 1; ++j) {

					extractRGB(pixelmap, i, j + 1);
					int r2 = r;
					int g2 = g;
					int b2 = b;

					extractRGB(pixelmap, i, j - 1);
					int r1 = r;
					int g1 = g;
					int b1 = b;

					t1 = (double) (r2 - r1) / (column[j + 1] - column[j - 1]);
																				
					t2 = (double) (g2 - g1) / (column[j + 1] - column[j - 1]);
					t3 = (double) (b2 - b1) / (column[j + 1] - column[j - 1]);
					gradientY[i][j] = (t1 + t2 + t3) / (3.0 * 255.0);
				}
			}
		}
	}

	
	public void calculateGradient(int a[][], int ih, int iw) {

		gradientX = new double[ih][iw];
		gradientY = new double[ih][iw];

		int[] row = new int[ih];
		int[] column = new int[iw];

		for (int i = 0; i < ih; ++i) {
			row[i] = i + 1;
		}

		for (int i = 0; i < iw; ++i) {
			column[i] = i + 1;
		}

		if (ih > 1) {
			for (int j = 0; j < iw; ++j) {
				gradientY[0][j] = (double) (a[1][j] - a[0][j]) / (row[1] - row[0]);
				gradientY[ih - 1][j] = (double) (a[ih - 1][j] - a[ih - 2][j]) / (row[ih - 1] - row[ih - 2]);
			}
		}

		if (ih > 2) {
			for (int i = 1; i < ih - 1; ++i) {
				for (int j = 0; j < iw; ++j) {
					gradientY[i][j] = (double) (a[i + 1][j] - a[i - 1][j]) / (row[i + 1] - row[i - 1]);
				}
			}
		}

		if (iw > 1) {
			for (int j = 0; j < ih; ++j) {
				gradientX[j][0] = (double) (a[j][1] - a[j][0]) / (column[1] - column[0]);
				gradientX[j][iw - 1] = (double) (a[j][iw - 1] - a[j][iw - 2]) / (column[iw - 1] - column[iw - 2]);
			}
		}

		if (iw > 2) {
			for (int i = 0; i < ih; ++i) {
				for (int j = 1; j < iw - 1; ++j) {
					gradientX[i][j] = (double) (a[i][j + 1] - a[i][j - 1]) / (column[j + 1] - column[j - 1]);
				}
			}
		}
	}

	
	void extractRGB(int img[][], int i, int j) {
		r = 0xff & img[i][j] >> 16;
		g = 0xff & img[i][j] >> 8;
		b = 0xff & img[i][j];
	}

    int[] bestExemplar2(int N, int M, int startX,int startY, int m,int n, int[][] sourceRegion,double[][] toFill,int[][] pixelmap,int[][] rIp,int[][]bIp,int[][] gIp) {

        double patchErr = 0.0, err = 0.0, bestErr = 99999999999999999999.0, bestPatchErr1 = 99999999999999999999.0;
        int[] best = { 0, 0, 0, 0 };
        Boolean skipPatchFlag;
        int i, j, ii, jj, ii2, jj2, I, J;


        for (j = startX; j < N; j++) {
            J = j + n - 1;
            for (i = startY; i < M; i++) {
                I = i + m - 1;

                skipPatchFlag = false;

                double meanR = 0.0;
                double meanG = 0.0;
                double meanB = 0.0;


                for (jj = j, jj2 = 0; jj <= J; jj++, jj2++) {
                    for (ii = i, ii2 = 0; ii <= I; ii++, ii2++) {


                        if (sourceRegion[ii][jj] != 1) {
                            skipPatchFlag = true;
                            break;
                        }
                        if (toFill[ii2][jj2] == 0) {
                            int rImage = 0xff & pixelmap[ii][jj] >> 16;
                            int gImage = 0xff & pixelmap[ii][jj] >> 8;
                            int bImage = 0xff & pixelmap[ii][jj];


                            err = rImage - rIp[ii2][jj2];
                            patchErr += err * err;
                            err = gImage - gIp[ii2][jj2];
                            patchErr += err * err;
                            err = bImage - bIp[ii2][jj2];
                            patchErr += err * err;

                            meanR += rImage;
                            meanG += gImage;
                            meanB += bImage;
                        }
                    }
                    if (skipPatchFlag) {
                        break;
                    }
                }


                if (!skipPatchFlag && patchErr < bestErr) {
                    bestErr = patchErr;
                    best[0] = i;
                    best[1] = I;
                    best[2] = j;
                    best[3] = J;


                    double patchErr1 = 0.0;
                    for (jj = j, jj2 = 0; jj <= J; jj++, jj2++) {
                        for (ii = i, ii2 = 0; ii <= I; ii++, ii2++) {
                            if (toFill[ii2][jj2] == 1) {
                                int rImage = 0xff & pixelmap[ii][jj] >> 16;
                                int gImage = 0xff & pixelmap[ii][jj] >> 8;
                                int bImage = 0xff & pixelmap[ii][jj];

                                err = rImage - meanR;
                                patchErr1 += err * err;
                                err = gImage - meanG;
                                patchErr1 += err * err;
                                err = bImage - meanB;
                                patchErr1 += err * err;
                            }
                        }
                    }
                    bestPatchErr1 = patchErr1;
                } else if (!skipPatchFlag && patchErr == bestErr) {

                    double patchErr1 = 0.0;
                    for (jj = j, jj2 = 0; jj <= J; jj++, jj2++) {
                        for (ii = i, ii2 = 0; ii <= I; ii++, ii2++) {
                            if (toFill[ii2][jj2] == 1) {
                                int rImage = 0xff & pixelmap[ii][jj] >> 16;
                                int gImage = 0xff & pixelmap[ii][jj] >> 8;
                                int bImage = 0xff & pixelmap[ii][jj];

                                err = rImage - meanR;
                                patchErr1 += err * err;
                                err = gImage - meanG;
                                patchErr1 += err * err;
                                err = bImage - meanB;
                                patchErr1 += err * err;
                            }
                        }
                    }

                    if (bestPatchErr1 > patchErr1) {
                        best[0] = i;
                        best[1] = I;
                        best[2] = j;
                        best[3] = J;
                        bestPatchErr1 = patchErr1;
                    }
                }

                patchErr = 0.0;
            }
        }

        return best;

    }
}
