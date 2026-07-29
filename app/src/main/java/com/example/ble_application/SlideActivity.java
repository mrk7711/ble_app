package com.example.ble_application;
import android.Manifest;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.viewpager2.widget.ViewPager2;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SlideActivity extends AppCompat {
    private BluetoothGatt bluetoothGatt;
    private BluetoothGattCharacteristic ledCharacteristic;
    private BluetoothGattCharacteristic i2cCharacteristic;
    private ViewPager2 viewPager;
    private SliderAdapter sliderAdapter;
    private Button b1,b2,b3,b4,b5,b6;
    private ImageButton i1,i2,i3,i4;
    private SeekBar s1,s2;
    private TextView t1;
    private int x;
    SliderItem item;
    private static final UUID SERVICE_UUID = UUID.fromString("18424398-7cbc-11e9-8f9e-2a86e4085a59");
    private static final UUID I2C_CHARACTERISTIC_UUID = UUID.fromString("5b87b4ef-3bfa-76a8-e642-92933c31434c");        //Read_Char
    private static final UUID LED_CHARACTERISTIC_UUID = UUID.fromString("5a87b4ef-3bfa-76a8-e642-92933c31434f");        //Write_Char
    private int numberOfSlides = 4;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true)
        {
            @Override
            public void handleOnBackPressed()
            {
                showExitDialog2();
            }
        });
        setContentView(R.layout.activity_slide);
        viewPager = findViewById(R.id.viewPager);
        b1=findViewById(R.id.button1);
        b2=findViewById(R.id.button2);
        b3=findViewById(R.id.statusButton);
        b4=findViewById(R.id.myappButton);
        b5=findViewById(R.id.moreButton);
        b6=findViewById(R.id.save);
        i1=findViewById(R.id.mutepic1);
        i2=findViewById(R.id.mutepic2);
        i3=findViewById(R.id.mutepic3);
        i4=findViewById(R.id.mutepic4);
        s1=findViewById(R.id.slider1);
        s2=findViewById(R.id.slider2);
        t1=findViewById(R.id.show);
        bluetoothGatt = BluetoothManager.getInstance().getBluetoothGatt();
        BluetoothGattService service = bluetoothGatt.getService(SERVICE_UUID);
        ledCharacteristic = service.getCharacteristic(LED_CHARACTERISTIC_UUID);
        i2cCharacteristic = service.getCharacteristic(I2C_CHARACTERISTIC_UUID);

        // لیست صفحات
        List<SliderItem> sliderItems = new ArrayList<>();
        sliderItems.add(new SliderItem(R.drawable.p5, "P1"));
        sliderItems.add(new SliderItem(R.drawable.p6, "P2"));
        sliderItems.add(new SliderItem(R.drawable.p7, "P3"));
        sliderItems.add(new SliderItem(R.drawable.p8, "P4"));

        // تنظیم آداپتر برای ViewPager
        sliderAdapter = new SliderAdapter(sliderItems);
        viewPager.setAdapter(sliderAdapter);
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                item = sliderItems.get(position);
                writeRegisters(position); // نوشتن رجیسترها بر اساس اسلاید فعلی
            }
        });
        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String mode = item.getTitle();
                switch (mode)
                {
                    case "P1" :
                        startActivity(new Intent(SlideActivity.this,NoiseReduction.class));
                        break;
                    case "P2" :
                        startActivity(new Intent(SlideActivity.this,NoiseReduction_Mode2.class));
                        break;
                    case "P3" :
                        startActivity(new Intent(SlideActivity.this,NoiseReduction_Mode3.class));
                        break;
                    case "P4" :
                        startActivity(new Intent(SlideActivity.this,NoiseReduction_Mode4.class));
                        break;
                }
            }
        });
        b2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String mode = item.getTitle();
                switch (mode)
                {
                    case "P1" :
                        startActivity(new Intent(SlideActivity.this,SoundEnhancer.class));
                        break;
                    case "P2" :
                        startActivity(new Intent(SlideActivity.this, SoundEnhancer_Mode2.class));
                        break;
                    case "P3" :
                        startActivity(new Intent(SlideActivity.this,SoundEnhancer_Mode3.class));
                        break;
                    case "P4" :
                        startActivity(new Intent(SlideActivity.this,SoundEnhancer_Mode4.class));
                        break;
                }
            }
        });
        i1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                s1.setProgress(0);
                t1.setVisibility(View.INVISIBLE);
                setregister(0);
            }
        });
        i2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                s2.setVisibility(View.VISIBLE);
                i3.setVisibility(View.VISIBLE);
                i4.setVisibility(View.VISIBLE);
                i2.setVisibility(View.INVISIBLE);
                //i1.setImageResource(R.drawable.r);
                i3.setImageResource(R.drawable.baseline_volume_up_24);
                x=s1.getProgress();
                s2.setProgress(x);
            }
        });
        i4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                s2.setVisibility(View.INVISIBLE);
                i4.setVisibility(View.INVISIBLE);
                i2.setVisibility(View.VISIBLE);
                i3.setVisibility(View.INVISIBLE);
                i1.setImageResource(R.drawable.baseline_volume_up_24);
            }
        });
        s1.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                //currentValueTextView.setText(String.valueOf(progress));
                viewPager.setAlpha(0.1f); // کاهش شفافیت برای مات کردن
                t1.setVisibility(View.VISIBLE);
                x = progress;
                if(x==0)
                {
                    i1.setImageResource(R.drawable.baseline_volume_off_24);
                }
                else
                {
                    i1.setImageResource(R.drawable.baseline_volume_up_24);
                }
                if(x==0)
                    t1.setText("0");
                if(x==1)
                    t1.setText("1");
                if (x==2)
                    t1.setText("2");
                if (x==3)
                    t1.setText("3");
                if (x==4)
                    t1.setText("4");
                if (x==5)
                    t1.setText("5");
                if (x==6)
                    t1.setText("6");
                if (x==7)
                    t1.setText("7");
                if (x==8)
                    t1.setText("8");
                if (x==9)
                    t1.setText("9");
                if (x==10) {
                    t1.setText("10");

                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // کاری انجام نمی‌شود
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // کاری انجام نمی‌شود
                //showToast(String.valueOf(progressChangedValue));
                viewPager.setAlpha(1.0f); // بازگشت به حالت عادی
                t1.setVisibility(View.GONE); // مخفی کردن متن
                //setregister(s1.getProgress());
                if(x==0)
                {
                    setregister(0);
                }
                if (x==1)
                {
                    setregister(1);
                }
                if (x==2)
                {
                    setregister(2);
                }
                if (x==3)
                {
                    setregister(3);
                }
                if (x==4)
                {
                    setregister(4);
                }
                if (x==5)
                {
                    setregister(5);
                }
                if (x==6)
                {
                    setregister(6);
                }
                if (x==7)
                {
                    setregister(7);
                }
                if (x==8)
                {
                    setregister(8);
                }
                if (x==9)
                {
                    setregister(9);
                }
                if (x==10)
                {
                    setregister(10);
                }
            }
        });
        b3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view)
            {
                //getregister();
                //startActivity(new Intent(SlideActivity.this, Statuspage.class));
            }
        });
        b4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SlideActivity.this, Myapppage.class));
            }
        });
        b5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SlideActivity.this, Morepage.class));
            }
        });
        b6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setregister(272);                //Save to EEPROM
            }
        });
    }

    private void writeRegisters(int position) {
        switch (position) {
            case 0:
                setregister(16);
                break;
            case 1:
                setregister(17);
                break;
            case 2:
                setregister(18);
                break;
            case 3:
                setregister(19);
                break;
        }
    }
    private void setregister(int x) {
        // Send command to turn on the LED to the microcontroller
        byte highByte = (byte) ((x >> 8) & 0xFF); // بایت بالا
        byte lowByte  = (byte) (x & 0xFF);        // بایت پایین
        byte[] command = new byte[]{highByte, lowByte}; // Command to turn on the LED
        ledCharacteristic.setValue(command);
        bluetoothGatt.writeCharacteristic(ledCharacteristic);
    }
//    private void getregister() {
//        bluetoothGatt.readCharacteristic(i2cCharacteristic);
//        byte[] data = i2cCharacteristic.getValue();
//        String hex = String.format("0x%08X", data);
//        Toast.makeText(SlideActivity.this, "Value = " + hex, Toast.LENGTH_SHORT).show();
//    }
    private void showExitDialog2()
    {
        new AlertDialog.Builder(this)
                .setTitle(R.string.ExitBLE)
                .setMessage(R.string.sure)
                .setPositiveButton(R.string.yes, (dialog, which) ->
                {
                    if (ActivityCompat.checkSelfPermission(SlideActivity.this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
                    {
                        if (Build.VERSION.SDK_INT >= 31)
                        {
                            ActivityCompat.requestPermissions(SlideActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
                            return;
                        }
                    }
                    bluetoothGatt.disconnect();
                    bluetoothGatt.close();
                })
                .setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
