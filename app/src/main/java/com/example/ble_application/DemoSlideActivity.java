
package com.example.ble_application;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class DemoSlideActivity extends AppCompatActivity {

    private Button homeButton;
    private Button statusButton;
    private Button myappButton;
    private Button moreButton;

    private FragmentManager fragmentManager;

    private static final String HOME_TAG = "HOME";
    private static final String STATUS_TAG = "STATUS";
    private static final String MYAPP_TAG = "MYAPP";
    private static final String MORE_TAG = "MORE";

    // اصلاح مقدار اولیه
    private String currentTag = "";

    private static final String STATE_CURRENT_TAB = "CURRENT_TAB";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_demo_slide);

        fragmentManager = getSupportFragmentManager();

        initializeViews();
        setupNavigation();
        setupBackButton();

        if (savedInstanceState == null) {

            // ورود اولیه همیشه با Home
            showFragment(HOME_TAG);

        } else {

            currentTag = savedInstanceState.getString(
                    STATE_CURRENT_TAB,
                    HOME_TAG
            );

            // بازیابی وضعیت تب انتخاب شده
            updateNavigationUI(currentTag);
        }
    }

    private void initializeViews() {

        homeButton = findViewById(R.id.homeButton);
        statusButton = findViewById(R.id.statusButton);
        myappButton = findViewById(R.id.myappButton);
        moreButton = findViewById(R.id.moreButton);
    }

    private void setupNavigation() {

        homeButton.setOnClickListener(v ->
                showFragment(HOME_TAG)
        );

        statusButton.setOnClickListener(v ->
                showFragment(STATUS_TAG)
        );

        myappButton.setOnClickListener(v ->
                showFragment(MYAPP_TAG)
        );

        moreButton.setOnClickListener(v ->
                showFragment(MORE_TAG)
        );
    }

    private void showFragment(String tag) {

        if (tag.equals(currentTag)) {
            return;
        }

        FragmentTransaction transaction =
                fragmentManager.beginTransaction();

        Fragment currentFragment =
                fragmentManager.findFragmentByTag(currentTag);

        Fragment targetFragment =
                fragmentManager.findFragmentByTag(tag);

        // ساخت Fragment در صورت نیاز
        if (targetFragment == null) {

            targetFragment = createFragment(tag);

            if (targetFragment == null) {
                return;
            }

            transaction.add(
                    R.id.fragmentContainer,
                    targetFragment,
                    tag
            );
        }

        // مخفی کردن Fragment قبلی
        if (currentFragment != null && currentFragment.isAdded()) {
            transaction.hide(currentFragment);
        }

        // نمایش Fragment جدید
        transaction.show(targetFragment);

        transaction.commit();

        currentTag = tag;

        updateNavigationUI(tag);
    }

    private Fragment createFragment(String tag) {

        switch (tag) {

            case HOME_TAG:
                return new HomeFragment();

            case STATUS_TAG:
                return new StatusFragment();

            case MYAPP_TAG:
                return new MyAppFragment();

            case MORE_TAG:
                return new MoreFragment();

            default:
                return null;
        }
    }

    private void updateNavigationUI(String activeTag) {

        resetNavigationUI();

        Button activeButton = null;

        switch (activeTag) {

            case HOME_TAG:
                activeButton = homeButton;
                break;

            case STATUS_TAG:
                activeButton = statusButton;
                break;

            case MYAPP_TAG:
                activeButton = myappButton;
                break;

            case MORE_TAG:
                activeButton = moreButton;
                break;
        }

        if (activeButton != null) {

            int activeColor = getColor(R.color.arnica4);

            activeButton.setTextColor(activeColor);

            activeButton.setCompoundDrawableTintList(
                    ColorStateList.valueOf(activeColor)
            );
        }
    }

    private void resetNavigationUI() {

        Button[] buttons = {
                homeButton,
                statusButton,
                myappButton,
                moreButton
        };

        int normalColor = getColor(R.color.font);

        for (Button button : buttons) {

            button.setTextColor(normalColor);

            button.setCompoundDrawableTintList(
                    ColorStateList.valueOf(normalColor)
            );
        }
    }

    private void setupBackButton() {

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        if (!HOME_TAG.equals(currentTag)) {

                            showFragment(HOME_TAG);

                        } else {

                            showExitDialog();
                        }
                    }
                }
        );
    }

    private void showExitDialog() {

        new AlertDialog.Builder(this)
                .setTitle(R.string.Exitapp)
                .setMessage(R.string.sure)

                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    finishAffinity();
                })

                .setNegativeButton(R.string.no, (dialog, which) -> {
                    dialog.dismiss();
                })

                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString(
                STATE_CURRENT_TAB,
                currentTag
        );

        super.onSaveInstanceState(outState);
    }
}
