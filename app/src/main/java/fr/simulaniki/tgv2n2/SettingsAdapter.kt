package fr.simulaniki.tgv2n2

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class SettingsAdapter(
    private val settings: List<Settings>,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    override fun getItemViewType(position: Int): Int =
        when (settings[position]) {
            is Settings.Switch -> 0
            is Settings.Slider -> 1
            is Settings.Selection -> 2
            is Settings.Text -> 3
        }

    override fun getItemCount() = settings.size

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): RecyclerView.ViewHolder {
        // Ici, tu retournes le ViewHolder correspondant
        // au type de paramètre.
        TODO()
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
    ) {
        when (val setting = settings[position]) {
            is Settings.Text -> {
            }

            is Settings.Switch -> {
                // Afficher un Switch
            }

            is Settings.Slider -> {
                // Afficher un Slider
            }

            is Settings.Selection -> {
                // Afficher une sélection
            }
        }
    }
}
