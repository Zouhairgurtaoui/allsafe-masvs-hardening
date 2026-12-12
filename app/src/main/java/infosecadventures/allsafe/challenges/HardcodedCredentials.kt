package infosecadventures.allsafe.challenges

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import infosecadventures.allsafe.R
import infosecadventures.allsafe.utils.SnackUtil

class HardcodedCredentials : Fragment() {


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_hardcoded_credentials, container, false)
        val request: Button = view.findViewById(R.id.request)
        request.setOnClickListener {
            SnackUtil.simpleMessage(
                requireActivity(),
                "Login disabled: authentication must be handled by a secure server."
            )
        }
        return view
    }
}
