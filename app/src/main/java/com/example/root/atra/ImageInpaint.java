package com.example.root.atra;

import android.graphics.Bitmap;
import android.graphics.Color;

import java.util.Vector;
import java.lang.Boolean;


public class ImageInpaint {
	int iw, ih; 
	int pixels[]; 
	int pixelmap[][]; 
	int fillPixelmap[][]; 
	int sourceRegion[][]; 
	int initialSourceRegion[][]; 
	double fillRegion[][]; 
	double gradientX[][]; 
	double gradientY[][]; 
	double confidence[][]; 
	double data[][]; 
	GradientCalculator gc; 
	double omega = 0.7; 
	double Alpha = 0.2; 
	double Beta = 0.8; 
	int maxX; 
	int maxY; 
	int minX; 
	int minY; 
	int continuousCol = 0; 
	int continuousRow = 0; 
	public Boolean halt = false; 
	public Boolean completed = false; 
	final int diamX = 50; 
	final int diamY = 30; 
	private int pixelPosX; 
	private int pixelPosY; 
	int w = 3; 
	double con[][] = new double[][] { { 1, 1, 1 }, { 1, -8, 1 }, { 1, 1, 1 } };


	@SuppressWarnings("unchecked")
	public Bitmap init(Bitmap origImg) {

		halt = false;
		int i, j;
		try {

			iw = origImg.getWidth();
			ih = origImg.getHeight();

			
			pixels = new int[iw * ih];
			origImg.getPixels(pixels,0,iw,0,0,iw,ih);
						pixelmap = new int[ih][iw];

			for (i = 0; i < ih; i++) {
				for (j = 0; j < iw; j++) {
					pixelmap[i][j] = pixels[i * iw + j];
				}
			}

			origImg.getPixels(pixels,0,iw,0,0,iw,ih);
			fillPixelmap = new int[ih][iw];

			for (i = 0; i < ih; i++) {
				for (j = 0; j < iw; j++) {
					fillPixelmap[i][j] = pixels[i * iw + j];
				}
			}

		} catch (Exception e1) {

		}

		
		gc = new GradientCalculator();
		gc.calculateGradientFromImage(pixelmap, ih, iw); 
		gradientX = gc.gradientX;
		gradientY = gc.gradientY;

		initialize_confidence_term(); 
		initialize_data_term(); 

		fillRegion = new double[ih][iw]; 
		sourceRegion = new int[ih][iw]; 
		initialSourceRegion = new int[ih][iw]; 

		
		minX = iw;
		minY = ih;
		maxX = maxY = 0;

		int pixel, r, g, b, countrow, countcol;
		continuousRow = continuousCol = 0;
		for (i = 0; i < ih; i++) {
			countrow = 0;
			for (j = 0; j < iw; j++) {
				pixel = fillPixelmap[i][j];
				r = 0xff & pixel >> 16; 
				g = 0xff & pixel >> 8; 
				b = 0xff & pixel; 
				
				if (r == 0 && g == 255 && b == 0) {
					countrow++; 
					fillRegion[i][j] = 1;
					sourceRegion[i][j] = 0;
					initialSourceRegion[i][j] = 0;
					if (j < minX) {
						minX = j;
					}
					if (i < minY) {
						minY = i;
					}
					if (j > maxX) {
						maxX = j;
					}
					if (i > maxY) {
						maxY = i;
					}
				} else {
					if (countrow > continuousRow) {
						continuousRow = countrow;
					}
					countrow = 0;
					fillRegion[i][j] = 0;
					sourceRegion[i][j] = 1;
					initialSourceRegion[i][j] = 1;
				}
			}
		}

		for (i = 0; i < iw; ++i) {
			countcol = 0;
			for (j = 0; j < ih; ++j) {
				pixel = fillPixelmap[j][i];
				r = 0xff & pixel >> 16; 
				g = 0xff & pixel >> 8; 
				b = 0xff & pixel; 
				
				if (r == 0 && g == 255 && b == 0) {
					countcol++; 
				} else {
					if (countcol > continuousCol) {
						continuousCol = countcol;
					}
					countcol = 0;
				}
			}
		}


		Boolean flag = true; 
		double[][] temp = new double[ih][iw];
		double[][] sourceGradX = new double[ih][iw];
		double[][] sourceGradY = new double[ih][iw];

		Vector dR = new Vector(); 
		Vector Nx = new Vector(); 
		Vector Ny = new Vector(); 

		double count; 
		double Rcp; 
		double tempPriority; 
        int y=0;

		while (y<100) {


			temp = conv2(fillRegion, con);

			
			gc.calculateGradient(sourceRegion, ih, iw);

			sourceGradX = gc.gradientX;
			sourceGradY = gc.gradientY;

			dR.clear();
			Nx.clear();
			Ny.clear();

			// no 1
			for (i = 0; i < temp[0].length; i++) {
				for (j = 0; j < temp.length; j++) {
					if (temp[j][i] > 0) {
						dR.add(i * temp.length + j);
						Nx.add(sourceGradX[j][i]);
						Ny.add(sourceGradY[j][i]);
					}
				}
			}


			double[][] N = normr(Nx, Ny);

			Vector q = new Vector();
			count = 0.0;

			//no 2
			for (i = 0; i < dR.size(); i++) {
				int[][] Hp = getpatch(pixelmap, (Integer) dR.get(i));
				int Hp_len=Hp.length;
				int Hp0_len=Hp[0].length;
				for (j = 0; j < Hp_len; j++) {
					for (int k = 0; k < Hp0_len; k++) {
						int col = Hp[j][k] / ih;
						int row = Hp[j][k] % ih;
						if (fillRegion[row][col] == 0) {
							count += confidence[row][col];
							q.add(Hp[j][k]);
						}
					}
				}

				int col = (Integer) dR.get(i) / ih;
				int row = (Integer) dR.get(i) % ih;
				confidence[row][col] = count / (Hp_len * Hp0_len);
				count = 0;
			}


			double maxPriority = 0.0;
			int maxPriorityIndex = -1;
			// no 3
			for (i = 0; i < dR.size(); i++) {
				int col = (Integer) dR.get(i) / ih;
				int row = (Integer) dR.get(i) % ih;

				
				data[row][col] = Math.abs(gradientX[row][col] * N[i][0] + gradientY[row][col] * N[i][1]) + 0.001;

				
				Rcp = (1 - omega) * confidence[row][col] + omega;

				tempPriority = Alpha * Rcp + Beta * data[row][col]; 

				
				if (tempPriority >= maxPriority) {
					maxPriority = tempPriority;
					maxPriorityIndex = i;
				}
			}

			if (maxPriorityIndex == -1) {
				break; 
			}

			
			int[][] Hp = getpatch(pixelmap, (Integer) dR.get(maxPriorityIndex));

			int Hp_len=Hp.length;
			int Hp0_len=Hp[0].length;
			double[][] toFill = new double[Hp_len][Hp0_len];
			double[][] toFillTrans = new double[Hp0_len][Hp_len];

			// no 4
			for (i = 0; i < Hp_len; i++) {
				for (j = 0; j < Hp0_len; j++) {
					int col = Hp[i][j] / ih;
					int row = Hp[i][j] % ih;
					toFill[i][j] = fillRegion[row][col];
					toFillTrans[j][i] = fillRegion[row][col];
				}
			}

			pixelPosX = (Integer) dR.get(maxPriorityIndex) / ih;
			pixelPosY = (Integer) dR.get(maxPriorityIndex) % ih;
			
			int[] best = bestExemplar(Hp, toFillTrans, initialSourceRegion);

			int nRows = best[3] - best[2] + 1;
			int nCols = best[1] - best[0] + 1;

			
			int[][] X = new int[nRows][nCols];
			int[][] Y = new int[nRows][nCols];
			int[][] Hq = new int[nRows][nCols];
			//no 5
			for (i = 0; i < nRows; i++) {
				for (j = 0; j < nCols; j++) {
					X[i][j] = best[0] + j;
					Y[i][j] = best[2] + i;
					Hq[i][j] = X[i][j] + Y[i][j] * ih;
				}
			}

			int p = (Integer) dR.get(maxPriorityIndex);

			for (i = 0; i < (toFill.length); i++) {
				for (j = 0; j < toFill[0].length; j++) {
					if (toFill[i][j] != 0) {
						toFill[i][j] = 1;
						int col = Hp[i][j] / ih;
						int row = Hp[i][j] % ih;

						int col1 = Hq[i][j] / ih;
						int row1 = Hq[i][j] % ih;

						fillRegion[row][col] = 0; 
						sourceRegion[row][col] = 1; 

						
						confidence[row][col] = confidence[p % ih][p / ih];
						gradientX[row][col] = gradientX[row1][col1];
						gradientY[row][col] = gradientY[row1][col1];
						pixelmap[row][col] = pixelmap[row1][col1];

                        int color=Color.rgb(0xff & pixelmap[row1][col1] >> 16,0xff & pixelmap[row1][col1] >> 8,0xff & pixelmap[row1][col1]);
						origImg.setPixel(col,row,color);

					}
				}
			}



			if (halt) {
				break;
			}

				
			

			
			flag = false;
			for (i = 0; i < fillRegion.length; ++i) {
				for (j = 0; j < fillRegion[0].length; ++j) {
					if (fillRegion[i][j] == 1) {
						flag = true;
						break;
					}
				}
				if (flag) {
					break; 
				}
			}




			if (halt) {
				break; 
			}
			y++;

		}

		
		gc = null;
		if (!halt) {
			completed = true;
		} else {
			completed = false;
		}

		return origImg;
	}

	
	void initialize_confidence_term() {
		confidence = new double[ih][iw];
		for (int i = 0; i < ih; i++) {
			for (int j = 0; j < iw; j++) {
				int p = pixelmap[i][j];
				int r = 0xff & p >> 16;
				int g = 0xff & p >> 8;
				int b = 0xff & p;
				if (r == 0 && g == 255 && b == 0) {
					confidence[i][j] = 0;
				} else {
					confidence[i][j] = 1;
				}
			}
		}
	}

	
	void initialize_data_term() {
		data = new double[ih][iw];
		for (int i = 0; i < ih; i++) {
			for (int j = 0; j < iw; j++) {
				data[i][j] = -0.1;
			}
		}
	}

	double[][] conv2(double a[][], double b[][]) {
		int ra = a.length;
		int ca = a[0].length;

		// do full convolution
		double c[][] = new double[ra + 2][ca + 2];
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				int r1 = i;
				int r2 = r1 + ra - 1;
				int c1 = j;
				int c2 = c1 + ca - 1;
				for (int k = r1; k < r2; k++) {
					for (int l = c1; l < c2; l++) {
						c[k][l] = c[k][l] + b[i][j] * a[k - r1 + 1][l - c1 + 1];
					}
				}
			}
		}

		double out[][] = new double[ra][ca];
		// extract region of size(a) from c

		for (int i = 1; i < ra; i++) {
			for (int j = 1; j < ca; j++) {
				out[i][j] = c[i][j];
			}
		}
		return out;
	}


	double[][] normr(Vector X, Vector Y) {
		int size=X.size();
		double normalized[][] = new double[size][2];
		for (int i = 0; i < size; i++) {
			double temp1 = (Double) X.get(i);
			double temp2 = (Double) Y.get(i);

			temp1 *= temp1;
			temp2 *= temp2;

			double temp3;
			double temp_sum=temp1+temp2;
			if (temp_sum == 0) {
				temp3 = 0;
			} else {
				temp3 = 1 / (temp_sum);
				temp3 = Math.sqrt(temp3);
			}

			normalized[i][0] = temp3 * (Double) X.get(i);
			normalized[i][1] = temp3 * (Double) Y.get(i);
		}

		return normalized;
	}

	
	int[][] getpatch(int[][] pixelmap, int p) {

		int y;
		int x;

		p = p - 1;
		y = p / ih;
		p = p % ih;
		x = p + 1;

		int d1=x-w;
		int d2=y-w;

		int temp1 = d1>0?d1:0;
		int temp2 = Math.min(x + w, ih - 1); 
		int temp3 = d2>0?d2:0;
		int temp4 = Math.min(y + w, iw - 1); 

		
		
		int[][] N = new int[temp4 - temp3 + 1][temp2 - temp1 + 1];

		for (int i = 0; i < temp4 - temp3 + 1; i++) {
			for (int j = 0; j < temp2 - temp1 + 1; j++) {
				
				
				N[i][j] = temp1 + j + (temp3 + i) * ih;
			}
		}
		return N;
	}

	
	int[] bestExemplar(int[][] Hp, double[][] toFill, int[][] sourceRegion) {
		int toFill_len=toFill.length;
		int toFill0_len=toFill[0].length;
		int[][] Ip = new int[toFill_len][toFill0_len];

		for (int i = 0; i < toFill0_len; i++) {
			for (int j = 0; j < toFill_len; j++) {
				int col = Hp[i][j] / ih;
				int row = Hp[i][j] % ih;
				Ip[j][i] = pixelmap[row][col];
			}
		}

		int m=Ip.length;
		int n=Ip[0].length;
		int[][] rIp = new int[m][n];
		int[][] gIp = new int[m][n];
		int[][] bIp = new int[m][n];

		for (int i = 0; i < m; ++i) {
			for (int j = 0; j < n; ++j) {

				rIp[i][j] = 0xff & Ip[i][j] >> 16;
				gIp[i][j] = 0xff & Ip[i][j] >> 8;
				bIp[i][j] = 0xff & Ip[i][j];
			}
		}

		int startX;
		int startY;
		int endX;
		int endY;
		int mm, nn;

			startX = Math.max(0, pixelPosX - n / 2 - continuousRow - diamX / 2);


			startY = Math.max(0, pixelPosY - m / 2 - continuousCol - diamY / 2);


			endX = Math.min(pixelmap[0].length - 1, pixelPosX + n / 2 + continuousRow + diamX / 2);
			endY = Math.min(pixelmap.length - 1, pixelPosY + m / 2 + continuousCol + diamY / 2);

			mm = endY - startY + 1;
			nn = endX - startX + 1;

		return gc.bestExemplar2(startX-n+nn+1,startY-m+mm+1,startX,startY,m,n,sourceRegion,toFill,pixelmap,rIp,bIp,gIp);

	}



}
