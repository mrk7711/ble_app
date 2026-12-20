package com.example.ble_application;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class MoreFragment extends Fragment {

    private TextView header;

    private View settingsScroll;

    private View fragmentContainer;

    private AlertDialog confirmation;

    private OnBackPressedCallback backCallback;

    private final FragmentManager.OnBackStackChangedListener
            backStackListener = this::updateContent;

    public MoreFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_more,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        header = view.findViewById(R.id.label);

        settingsScroll =
                view.findViewById(R.id.settings_scroll);

        fragmentContainer =
                view.findViewById(R.id.fragment_container);

        // Exit Demo Mode

        view.findViewById(R.id.exit_demo_mode)
                .setOnClickListener(v -> exitDemoMode());

        // About

        view.findViewById(R.id.about_label)
                .setOnClickListener(v -> loadAboutFragment());

        // Exit Application

        view.findViewById(R.id.exit_application)
                .setOnClickListener(v -> showExitDialog());

        // Header

        header.setOnClickListener(v -> {

            FragmentManager fm =
                    getChildFragmentManager();

            if (fm.getBackStackEntryCount() > 0) {

                fm.popBackStack();
            }
        });

        // Back Button

        backCallback = new OnBackPressedCallback(false) {

            @Override
            public void handleOnBackPressed() {

                FragmentManager fm =
                        getChildFragmentManager();

                if (fm.getBackStackEntryCount() > 0) {

                    fm.popBackStack();
                }
            }
        };

        requireActivity()
                .getOnBackPressedDispatcher()
                .addCallback(
                        getViewLifecycleOwner(),
                        backCallback
                );

        getChildFragmentManager()
                .addOnBackStackChangedListener(
                        backStackListener
                );

        updateContent();
    }

    private void exitDemoMode() {

        Intent intent = new Intent(
                requireContext(),
                SecondActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);

        requireActivity().finish();
    }

    private void loadAboutFragment() {

        FragmentManager fm =
                getChildFragmentManager();

        if (fm.isStateSaved() ||
                fm.getBackStackEntryCount() > 0) {

            return;
        }

        fm.beginTransaction()
                .replace(
                        R.id.fragment_container,
                        new AboutFragment()
                )
                .addToBackStack("about")
                .commit();
    }

    private void updateContent() {

        if (header == null ||
                settingsScroll == null ||
                fragmentContainer == null) {

            return;
        }

        boolean about = getChildFragmentManager()
                .getBackStackEntryCount() > 0;

        settingsScroll.setVisibility(
                about ? View.GONE : View.VISIBLE
        );

        fragmentContainer.setVisibility(
                about ? View.VISIBLE : View.GONE
        );

        header.setText(
                about
                        ? local(
                        "بازگشت به تنظیمات",
                        "Back to Settings"
                )
                        : getString(R.string.More)
        );

        header.setClickable(about);

        header.setFocusable(about);

        if (backCallback != null) {

            backCallback.setEnabled(
                    about && isResumed()
            );
        }
    }

    private void showExitDialog() {

        if (confirmation != null &&
                confirmation.isShowing()) {

            return;
        }

        confirmation = new AlertDialog.Builder(
                requireContext()
        )

                .setTitle(R.string.Exitapp)

                .setMessage(R.string.sure)

                .setPositiveButton(
                        R.string.yes,
                        (dialog, which) -> {

                            requireActivity()
                                    .finishAffinity();
                        }
                )

                .setNegativeButton(
                        R.string.no,
                        (dialog, which) -> {

                            dialog.dismiss();
                        }
                )

                .show();
    }

    private String local(String fa, String en) {

        return "fa".equals(
                getResources().getConfiguration()
                        .locale.getLanguage()
        ) ? fa : en;
    }

    @Override
    public void onResume() {

        super.onResume();

        updateContent();
    }

    @Override
    public void onPause() {

        if (backCallback != null) {

            backCallback.setEnabled(false);
        }

        super.onPause();
    }

    @Override
    public void onDestroyView() {

        getChildFragmentManager()
                .removeOnBackStackChangedListener(
                        backStackListener
                );

        if (confirmation != null) {

            confirmation.dismiss();

            confirmation = null;
        }

        header = null;

        settingsScroll = null;

        fragmentContainer = null;

        backCallback = null;

        super.onDestroyView();
    }
}