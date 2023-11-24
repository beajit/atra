package com.example.root.atra;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Environment;
import android.support.v7.app.AppCompatActivity;
import android.util.SparseArray;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.vision.Frame;
import com.google.android.gms.vision.text.TextBlock;
import com.google.android.gms.vision.text.TextRecognizer;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    static final int REQUEST_IMAGE_GET=1;
    static Bitmap btp_img = null;
    ImageView imageView,imageViewProcessed;
    EditText editText;
    Bitmap newBitmap;

    ImageInpaint im =new ImageInpaint();

    int pi[];
    int ip[];
    static int orgWidth;
    static int orgHeight;

    static boolean flag=true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btp_img=BitmapFactory.decodeResource(getResources(),R.drawable.tap);
        editText=(EditText) findViewById(R.id.editText);
        editText.setTextSize(9);
        imageView=(ImageView) findViewById(R.id.imageView);
        imageViewProcessed=(ImageView) findViewById(R.id.imageViewProcessed);
        imageView.setImageBitmap(btp_img);

    }


    public void chooseImage(View view){

        Intent intent =new Intent();
        intent.setAction(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_IMAGE_GET);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {


        InputStream in_stream;

        if (resultCode == Activity.RESULT_OK && requestCode == REQUEST_IMAGE_GET)

            try {
                if (btp_img != null) {
                    btp_img.recycle();
                }

                in_stream = getContentResolver().openInputStream(data.getData());
                btp_img=BitmapFactory.decodeStream(in_stream);
                imageView.setImageBitmap(btp_img);
                in_stream.close();
                flag=true;

            }  catch (IOException e) {
                e.printStackTrace();
            }
        super.onActivityResult(requestCode, resultCode, data);
    }


    public void process(View view){

        if(flag){

        orgWidth=btp_img.getWidth();
        orgHeight=btp_img.getHeight();


        pi=new int[orgHeight*orgWidth];
        ip=new int[orgHeight*orgWidth];


        newBitmap = Bitmap.createBitmap(orgWidth, orgHeight, Bitmap.Config.ARGB_8888);

        btp_img.getPixels(pi,0,orgWidth,0,0,orgWidth,orgHeight);
        newBitmap.setPixels(pi,0,orgWidth, 0,0,orgWidth,orgHeight);


        TextRecognizer textRecognizer = new TextRecognizer.Builder(getApplicationContext()).build();

        if (!textRecognizer.isOperational()) {
            Toast.makeText(MainActivity.this, "Detector dependencies are not yet available", Toast.LENGTH_LONG).show();
        }
        else {
            Frame frame = new Frame.Builder().setBitmap(btp_img).build();
            SparseArray<TextBlock> items = textRecognizer.detect(frame);
            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < items.size(); ++i) {
                TextBlock item = items.valueAt(i);
                Rect rect = new Rect(item.getBoundingBox());

                int w = rect.width(), h = rect.height();
                int l = rect.left;
                int t = rect.top;
                int[] pixels = new int[w * h];

                for (int z = 0; z < w * h; z++) {
                    pixels[z] = Color.rgb(0, 255, 0);
                }

                newBitmap.setPixels(pixels, 0, w, l, t, w, h);


                stringBuilder.append(item.getValue());
                stringBuilder.append("\n");

            }

            if (!(stringBuilder == null)) {
                editText.setText(stringBuilder);

                newBitmap  = im.init(newBitmap);




                imageViewProcessed.setImageBitmap(newBitmap);
            }

        }
            btp_img.recycle();

        }

        else {

            newBitmap = im.init(newBitmap);
            imageViewProcessed.setImageBitmap(newBitmap);
        }
        flag=false;
        Toast.makeText(getApplicationContext(),"Processing completed", Toast.LENGTH_LONG).show();
    }

    public void saveImage(View view){
        File sdCardDirectory = Environment.getExternalStorageDirectory();

        File image = new File(sdCardDirectory+"/Atra", System.currentTimeMillis()+".png");

        boolean success = false;

        FileOutputStream outStream;
        try {

            outStream = new FileOutputStream(image);
            newBitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream);
        /* 100 to keep full quality of the image */

            outStream.flush();
            outStream.close();
            success = true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (success) {
            Toast.makeText(getApplicationContext(), "Image saved with success",
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(getApplicationContext(),
                    "Error during image saving", Toast.LENGTH_LONG).show();
        }

    }

}
