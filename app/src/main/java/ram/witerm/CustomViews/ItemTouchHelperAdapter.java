package ram.witerm.CustomViews;

import android.support.v7.widget.RecyclerView;

/**
 * Created by Kamilla on 2/20/2018.
 */

public interface ItemTouchHelperAdapter {

    boolean onItemMove(int fromPosition, int toPosition);

    void onItemDismiss(int position);

    boolean canDropOver(RecyclerView recyclerView, RecyclerView.ViewHolder current, RecyclerView.ViewHolder target);

    void onItemRelease();
}
