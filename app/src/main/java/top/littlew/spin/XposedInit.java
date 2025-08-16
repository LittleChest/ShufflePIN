package top.littlew.spin;

import android.widget.TextView;
import android.widget.Button;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XposedInit implements IXposedHookLoadPackage {
    final List<Integer> digits = Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9);

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) {
        if (!lpparam.packageName.equals("com.android.systemui")) {
            return;
        }

        Class<?> keyguardPinBasedInputViewClass = XposedHelpers.findClass(
                "com.android.keyguard.KeyguardPinBasedInputView", lpparam.classLoader);

        XC_MethodHook pinShuffleHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Collections.shuffle(digits);

                for (Object button : (Object[]) XposedHelpers.getObjectField(param.thisObject, "mButtons")) {
                    if (button == null) continue;

                    int originalDigitIndex = XposedHelpers.getIntField(button, "mDigit");

                    if (originalDigitIndex < 0 || originalDigitIndex >= digits.size()) {
                        continue;
                    }

                    int newDigitValue = digits.get(originalDigitIndex);

                    XposedHelpers.setObjectField(button, "mDigit", newDigitValue);

                    TextView mDigitText = (TextView) XposedHelpers.getObjectField(button, "mDigitText");
                    if (mDigitText != null) mDigitText.setText(Integer.toString(newDigitValue));

                    if (button instanceof Button) ((Button) button).setContentDescription(Integer.toString(newDigitValue));
                }
            }
        };

        XposedHelpers.findAndHookMethod(
                keyguardPinBasedInputViewClass,
                "onFinishInflate",
                pinShuffleHook);

        XposedHelpers.findAndHookMethod(
                keyguardPinBasedInputViewClass,
                "resetPasswordText",
                pinShuffleHook);
    }
}
