package edu.uoc.uocludoteca

import android.animation.ObjectAnimator
import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import edu.uoc.uocludoteca.databinding.GameItemBinding
import edu.uoc.uocludoteca.model.ModGame
import edu.uoc.uocludoteca.net.ImageLoader
import kotlinx.coroutines.launch

class GamesRecyclerViewAdapter(
    private var values: MutableList<ModGame>,
    private val activity: Activity
) : RecyclerView.Adapter<GamesRecyclerViewAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = GameItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val game = values[position]
        holder.item = game

        holder.contentView.text = game.name
        holder.subtitleView.text =
            activity.getString(R.string.game_subtitle, game.players, game.minutes)

        //BEGIN-CODE-UOC-4.1
        /*
        holder.iconGame.setImageResource(
            when (game.id) {
                "1" -> R.drawable.game_cover_1
                "2" -> R.drawable.game_cover_2
                else -> R.drawable.game_cover_3
            }
        )
        */

        //END-CODE-UOC-4.1

        //BEGIN-CODE-UOC-4.2
        holder.iconGame.setImageResource(R.drawable.game_cover_default)
        (activity as AppCompatActivity).lifecycleScope.launch {
            val bitmap = ImageLoader.load(ImageLoader.coverUrl(game.id))
            if (bitmap != null && holder.item?.id == game.id) {
                holder.iconGame.setImageBitmap(bitmap)
            }
        }
        //END-CODE-UOC-4.2

        animateProgressBar(holder.progress, holder.progress.progress, game.level, 800)
        holder.progressText.text = activity.getString(R.string.percentage, game.level)

        holder.cardView.setOnClickListener {
            (activity as CollectionActivity).openChallenges(game.id)
        }
    }

    override fun getItemCount(): Int = values.size

    fun updateGames(games: List<ModGame>) {
        values = games.toMutableList()
        notifyDataSetChanged()
    }

    private fun animateProgressBar(progressBar: ProgressBar, start: Int, end: Int, duration: Int) {
        val animation = ObjectAnimator.ofInt(progressBar, "progress", start, end)
        animation.duration = duration.toLong()
        animation.interpolator = DecelerateInterpolator()
        animation.start()
    }

    inner class ViewHolder(binding: GameItemBinding) : RecyclerView.ViewHolder(binding.root) {
        val cardView = binding.cardView
        val iconGame = binding.iconGame
        val contentView = binding.content
        val subtitleView = binding.subtitle
        val progress = binding.progress
        val progressText = binding.progressText
        var item: ModGame? = null

        override fun toString(): String = super.toString() + " '" + contentView.text + "'"
    }
}
