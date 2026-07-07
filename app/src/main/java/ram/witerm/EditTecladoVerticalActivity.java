package ram.witerm;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.StaggeredGridLayoutManager;
import android.support.v7.widget.helper.ItemTouchHelper;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import ram.witerm.CustomViews.ButtonItem;
import ram.witerm.CustomViews.ClickListener;
import ram.witerm.CustomViews.DraggableStaggeredGridAdapter;
import ram.witerm.CustomViews.SimpleItemTouchHelperCallback;

public class EditTecladoVerticalActivity extends AppCompatActivity implements ClickListener{

    private static final String PREFS_TAG = "SharedPrefs";
    private static final String PRODUCT_TAG = "MyProduct";

    private StaggeredGridLayoutManager _sGridLayoutManager;

    private RecyclerView recyclerView;
    private DraggableStaggeredGridAdapter rcAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_teclado_vertical);

        recyclerView = (RecyclerView) findViewById(R.id.editVRecyclerView);

        List<ButtonItem> b = new ArrayList<>();
        List<ButtonItem> saved = getDataFromSharedPreferences();
        if(saved != null){
            b = saved;
        }

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int height = displayMetrics.heightPixels;
        int width = displayMetrics.widthPixels;


        RelativeLayout buttonContainer = (RelativeLayout) findViewById(R.id.edit_teclado_display);

        //recyclerView.getLayoutParams().height = (height/6) * 5;
        //buttonContainer.getLayoutParams().height = (height/6) * 1;

        recyclerView.getLayoutParams().height = ((height - 60)/7) * 6;
        buttonContainer.getLayoutParams().height = ((height - 60)/7) * 1;

        Button saveConfig = (Button) findViewById(R.id.saveKeyConfigV);

        saveConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DraggableStaggeredGridAdapter aux = (DraggableStaggeredGridAdapter) recyclerView.getAdapter();
                List<ButtonItem> config = aux.getItems();

                setDataFromSharedPreferences(config);

            }
        });




        recyclerView.setHasFixedSize(true);

        _sGridLayoutManager = new StaggeredGridLayoutManager(4,
                StaggeredGridLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(_sGridLayoutManager);
        /*
        _sGridLayoutManager = new SpannedGridLayoutManager(this,4,
                StaggeredGridLayoutManager.VERTICAL, false);
        */


        rcAdapter = new DraggableStaggeredGridAdapter(
                EditTecladoVerticalActivity.this, b);

        int spacingInPixels = 10;
        recyclerView.addItemDecoration(new EditTecladoVerticalActivity.GridSpacingItemDecoration(4, 10, true));



        rcAdapter.setClickListener(this);

        ItemTouchHelper.Callback callback =
                new SimpleItemTouchHelperCallback(rcAdapter);
        ItemTouchHelper touchHelper = new ItemTouchHelper(callback);
        touchHelper.attachToRecyclerView(recyclerView);

        recyclerView.setAdapter(rcAdapter);

    }



    private List<ButtonItem> getDataFromSharedPreferences(){
        Gson gson = new Gson();
        List<ButtonItem> productFromShared = new ArrayList<>();
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAG, Context.MODE_PRIVATE);
        String jsonPreferences = sharedPref.getString(PRODUCT_TAG, "");
        Log.d("GETSharedPreferences", jsonPreferences);
        Type type = new TypeToken<List<ButtonItem>>() {}.getType();
        productFromShared = gson.fromJson(jsonPreferences, type);



        return productFromShared;
    }

    private void setDataFromSharedPreferences(List<ButtonItem> curProduct){
        Gson gson = new Gson();
        String jsonCurProduct = gson.toJson(curProduct);
        Log.d("SharedPreferences", jsonCurProduct);
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAG, Context.MODE_PRIVATE);
        sharedPref.edit().remove(PREFS_TAG).commit();
        SharedPreferences.Editor editor = sharedPref.edit();

        editor.putString(PRODUCT_TAG, jsonCurProduct);
        editor.commit();
    }

    @Override
    public void onClick(View view, int position) {

        List<ButtonItem> buttons = rcAdapter.getItems();
        Toast.makeText(EditTecladoVerticalActivity.this, buttons.get(position).getButtonValue(),
                Toast.LENGTH_SHORT).show();



    }



    public class SpanningGridLayoutManager extends GridLayoutManager {

        public SpanningGridLayoutManager(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
            super(context, attrs, defStyleAttr, defStyleRes);
        }

        public SpanningGridLayoutManager(Context context, int spanCount) {
            super(context, spanCount);
        }

        public SpanningGridLayoutManager(Context context, int spanCount, int orientation, boolean reverseLayout) {
            super(context, spanCount, orientation, reverseLayout);
        }

        @Override
        public RecyclerView.LayoutParams generateDefaultLayoutParams() {
            return spanLayoutSize(super.generateDefaultLayoutParams());
        }

        @Override
        public RecyclerView.LayoutParams generateLayoutParams(Context c, AttributeSet attrs) {
            return spanLayoutSize(super.generateLayoutParams(c, attrs));
        }

        @Override
        public RecyclerView.LayoutParams generateLayoutParams(ViewGroup.LayoutParams lp) {
            return spanLayoutSize(super.generateLayoutParams(lp));
        }

        @Override
        public boolean checkLayoutParams(RecyclerView.LayoutParams lp) {
            return super.checkLayoutParams(lp);
        }

        private RecyclerView.LayoutParams spanLayoutSize(RecyclerView.LayoutParams layoutParams){
            if(getOrientation() == HORIZONTAL){
                layoutParams.width = (int) Math.round(getHorizontalSpace() / Math.ceil(getItemCount() / getSpanCount()));
            }
            else if(getOrientation() == VERTICAL){
                layoutParams.height = (int) Math.round(getVerticalSpace() / Math.ceil(getItemCount() / getSpanCount()));
            }
            return layoutParams;
        }

        @Override
        public boolean canScrollVertically() {
            return false;
        }
        @Override
        public boolean canScrollHorizontally() {
            return false;
        }

        private int getHorizontalSpace() {
            return getWidth() - getPaddingRight() - getPaddingLeft();
        }

        private int getVerticalSpace() {
            return getHeight() - getPaddingBottom() - getPaddingTop();
        }
    }


    public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

        private int spanCount;
        private int spacing;
        private boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }



        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view); // item position
            int column = position % spanCount; // item column

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount; // spacing - column * ((1f / spanCount) * spacing)
                outRect.right = (column + 1) * spacing / spanCount; // (column + 1) * ((1f / spanCount) * spacing)

                if (position < spanCount) { // top edge
                    outRect.top = spacing;
                }
                outRect.bottom = spacing; // item bottom
            } else {
                outRect.left = column * spacing / spanCount; // column * ((1f / spanCount) * spacing)
                outRect.right = spacing - (column + 1) * spacing / spanCount; // spacing - (column + 1) * ((1f /    spanCount) * spacing)
                if (position >= spanCount) {
                    outRect.top = spacing; // item top
                }
            }
        }
    }
}
