package com.websarva.wings.android.ex0701;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.datastore.preferences.core.MutablePreferences;
import androidx.datastore.preferences.core.Preferences;
import androidx.datastore.preferences.core.PreferencesKeys;
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder;
import androidx.datastore.rxjava3.RxDataStore;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;

public class MainActivity extends AppCompatActivity {

    private RxDataStore<Preferences> dataStore;
    private EditText etName;
    private RadioGroup rgDevice;

    private final Preferences.Key<String> nameKey =
            PreferencesKeys.stringKey("name");

    private final Preferences.Key<Integer> deviceKey =
            PreferencesKeys.intKey("device");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left + 16,
                            systemBars.top + 16,
                            systemBars.right + 16,
                            systemBars.bottom + 16);
                    return insets;
                });

        etName = findViewById(R.id.etName);
        rgDevice = findViewById(R.id.rgDevice);

        // DataStoreの生成
        dataStore = new RxPreferenceDataStoreBuilder(
                this, "settings").build();

        // 保存されたデータの取得
        dataStore.data()
                .firstOrError()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(prefs -> {
                    String name = prefs.get(nameKey);
                    Integer device = prefs.get(deviceKey);

                    if (name != null) {
                        etName.setText(name);
                    }

                    if (device != null) {
                        rgDevice.check(device);
                    }

                    setListeners();
                });
    }

    private void setListeners() {

        // 氏名の入力イベント
        etName.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                String name = s.toString();

                dataStore.updateDataAsync(prefsIn -> {
                    MutablePreferences prefs =
                            prefsIn.toMutablePreferences();

                    prefs.set(nameKey, name);

                    return Single.just(prefs);
                }).subscribe();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // 機種の選択イベント
        rgDevice.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    dataStore.updateDataAsync(prefsIn -> {
                        MutablePreferences prefs =
                                prefsIn.toMutablePreferences();

                        prefs.set(deviceKey, checkedId);

                        return Single.just(prefs);
                    }).subscribe();
                });
    }
}