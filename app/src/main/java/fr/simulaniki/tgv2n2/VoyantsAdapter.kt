package fr.simulaniki.tgv2n2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class VoyantsAdapter(
    private val voyants: MutableList<Int>,
) : RecyclerView.Adapter<VoyantsAdapter.VoyantsViewHolder>() {
    inner class VoyantsViewHolder(
        itemView: View,
    ) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.voyantFrame)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): VoyantsViewHolder {
        val view =
            LayoutInflater
                .from(parent.context)
                .inflate(R.layout.voyant, parent, false)

        return VoyantsViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: VoyantsViewHolder,
        position: Int,
    ) {
        val voyant = voyants[position]

        if (voyant == 0) {
            holder.image.visibility = View.INVISIBLE
        } else {
            holder.image.visibility = View.VISIBLE
            holder.image.setImageResource(voyant)
        }
    }

    override fun getItemCount(): Int = voyants.size
}
