package ch.bretscherhochstrasser.cleanme.welcome

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ch.bretscherhochstrasser.cleanme.databinding.ItemWelcomePageBinding

class WelcomePageAdapter(private val pages: List<WelcomePage>) :
    RecyclerView.Adapter<WelcomePageAdapter.PageViewHolder>() {

    class PageViewHolder(val binding: ItemWelcomePageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        return PageViewHolder(
            ItemWelcomePageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val page = pages[position]
        holder.binding.welImage.setImageResource(page.image)
        holder.binding.welTitle.setText(page.title)
        holder.binding.welDescription.setText(page.description)
    }

    override fun getItemCount(): Int = pages.size
}
