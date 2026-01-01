package ma.projet.restclient.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ma.projet.restclient.R
import ma.projet.restclient.entities.Compte
import java.util.ArrayList

class CompteAdapter(
    private val onDeleteClickListener: OnDeleteClickListener,
    private val onUpdateClickListener: OnUpdateClickListener
) : RecyclerView.Adapter<CompteAdapter.CompteViewHolder>() {

    interface OnDeleteClickListener {
        fun onDeleteClick(compte: Compte)
    }

    interface OnUpdateClickListener {
        fun onUpdateClick(compte: Compte)
    }

    private val comptes: MutableList<Compte> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_compte, parent, false)
        return CompteViewHolder(view)
    }

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) {
        val compte = comptes[position]
        holder.bind(compte)
    }

    override fun getItemCount(): Int {
        return comptes.size
    }

    fun updateData(newComptes: List<Compte>) {
        this.comptes.clear()
        this.comptes.addAll(newComptes)
        notifyDataSetChanged()
    }

    inner class CompteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvId: TextView = itemView.findViewById(R.id.tvId)
        private val tvSolde: TextView = itemView.findViewById(R.id.tvSolde)
        private val tvType: TextView = itemView.findViewById(R.id.tvType)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
        private val btnUpdate: Button = itemView.findViewById(R.id.btnEdit)

        fun bind(compte: Compte) {
            tvId.text = "ID: ${compte.id}"
            tvSolde.text = String.format("Solde: %.2f", compte.solde)
            tvType.text = "Type: ${compte.type}"
            tvDate.text = "Date: ${compte.dateCreation}"

            btnDelete.setOnClickListener {
                onDeleteClickListener.onDeleteClick(compte)
            }

            btnUpdate.setOnClickListener {
                onUpdateClickListener.onUpdateClick(compte)
            }
        }
    }
}
