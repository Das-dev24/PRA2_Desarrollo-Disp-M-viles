package edu.uoc.uocludoteca

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.recyclerview.widget.RecyclerView
import edu.uoc.uocludoteca.databinding.ChallengeItemBinding
import edu.uoc.uocludoteca.model.ModChallenge

class ChallengesRecyclerViewAdapter(
    private val values: List<ModChallenge>,
    private val activity: ChallengesActivity
) : RecyclerView.Adapter<ChallengesRecyclerViewAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ChallengeItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val challenge = values[position]
        holder.item = challenge

        holder.challengeName.text = challenge.name
        holder.check.isChecked = challenge.bValue
        holder.challengeCount.text =
            activity.getString(R.string.challenge_count, if (challenge.bValue) 1 else 0, 1)

        if (holder.checkWatcher == null) {
            holder.checkWatcher = CompoundButton.OnCheckedChangeListener { _, isChecked ->
                holder.item?.bValue = isChecked
                holder.challengeCount.text =
                    activity.getString(R.string.challenge_count, if (isChecked) 1 else 0, 1)
                activity.viewModel.onChallengeChanged(activity.gameId)
            }
            holder.check.setOnCheckedChangeListener(holder.checkWatcher)
        }
    }

    override fun getItemCount(): Int = values.size

    inner class ViewHolder(binding: ChallengeItemBinding) : RecyclerView.ViewHolder(binding.root) {
        val challengeName = binding.challengeName
        val challengeCount = binding.challengeCount
        val check = binding.completionCheckbox
        var checkWatcher: CompoundButton.OnCheckedChangeListener? = null
        var item: ModChallenge? = null

        override fun toString(): String = super.toString() + " '" + challengeName.text + "'"
    }
}
