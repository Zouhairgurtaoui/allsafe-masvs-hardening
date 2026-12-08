
package infosecadventures.allsafe.challenges;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.fragment.app.Fragment;

import infosecadventures.allsafe.R;
import infosecadventures.allsafe.utils.SnackUtil;

public class InsecureSharedPreferences extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_insecure_shared_preferences,
                container,
                false
        );

        EditText username = view.findViewById(R.id.username);
        EditText password = view.findViewById(R.id.password);
        EditText passwordAgain = view.findViewById(R.id.passwordAgain);
        Button register = view.findViewById(R.id.register);

        register.setOnClickListener(v -> {

            String user = username.getText().toString();
            String pass = password.getText().toString();
            String passAgain = passwordAgain.getText().toString();

            if (user.isEmpty() || pass.isEmpty() || passAgain.isEmpty()) {

                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "Please, fill out the form!"
                );

            } else if (!pass.equals(passAgain)) {

                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "Passwords don't match!"
                );

            } else {

                SharedPreferences preferences =
                        requireActivity().getSharedPreferences(
                                "user",
                                Context.MODE_PRIVATE
                        );

                SharedPreferences.Editor editor = preferences.edit();

                // Store only the username.
                editor.putString("username", user);

                // Remove any previously stored plaintext password.
                editor.remove("password");

                editor.apply();

                // Clear sensitive values from the input fields.
                password.setText("");
                passwordAgain.setText("");

                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "Successful registration!"
                );
            }
        });

        return view;
    }
}
