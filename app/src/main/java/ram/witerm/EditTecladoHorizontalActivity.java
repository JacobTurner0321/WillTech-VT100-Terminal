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
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import ram.witerm.CustomViews.ButtonItem;
import ram.witerm.CustomViews.ClickListener;
import ram.witerm.CustomViews.DefaultKeyboard;
import ram.witerm.CustomViews.DraggableStaggeredGridAdapter;
import ram.witerm.CustomViews.DraggableStaggeredGridHorizontalAdapter;
import ram.witerm.CustomViews.SimpleItemTouchHelperCallback;

public class EditTecladoHorizontalActivity extends AppCompatActivity implements ClickListener{

    private static final String PREFS_TAGH = "SharedPrefsH";
    private static final String PRODUCT_TAGH = "MyProductH";

    private StaggeredGridLayoutManager _sGridLayoutManager;

    private RecyclerView recyclerView;
    private DraggableStaggeredGridHorizontalAdapter rcAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_teclado_horizontal);


        recyclerView = (RecyclerView) findViewById(R.id.editHRecyclerView);

        List<ButtonItem> b = new ArrayList<>();
        List<ButtonItem> saved = getHorizontalDataFromSharedPreferences();
        if(saved == null){
            DefaultKeyboard defaultKeyboard = new DefaultKeyboard();
            b = defaultKeyboard.getDefaultKeysHorizontal();
        }else {
            b = saved;
        }


        Gson gson = new Gson();

        Log.d("SeeJson", gson.toJson(getHorizontalDataFromSharedPreferences()));







        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int height = displayMetrics.heightPixels;
        int width = displayMetrics.widthPixels;


        RelativeLayout buttonContainer = (RelativeLayout) findViewById(R.id.edit_teclado_displayH);

        //recyclerView.getLayoutParams().height = (height/6) * 5;
        //buttonContainer.getLayoutParams().height = (height/6) * 1;

        recyclerView.getLayoutParams().height = ((height - 60)/7) * 6;
        buttonContainer.getLayoutParams().height = ((height - 60)/7) * 1;

        Button saveConfig = (Button) findViewById(R.id.saveKeyConfigH);

        saveConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DraggableStaggeredGridHorizontalAdapter aux = (DraggableStaggeredGridHorizontalAdapter) recyclerView.getAdapter();
                List<ButtonItem> config = aux.getItems();

                setHorizontalDataFromSharedPreferences(config);

            }
        });




        recyclerView.setHasFixedSize(true);

        _sGridLayoutManager = new StaggeredGridLayoutManager(11,
                StaggeredGridLayoutManager.VERTICAL);


        recyclerView.setLayoutManager(_sGridLayoutManager);
        /*
        _sGridLayoutManager = new SpannedGridLayoutManager(this,4,
                StaggeredGridLayoutManager.VERTICAL, false);
        */


        rcAdapter = new DraggableStaggeredGridHorizontalAdapter(
                EditTecladoHorizontalActivity.this, b);

        int spacingInPixels = 10;
        recyclerView.addItemDecoration(new EditTecladoHorizontalActivity.GridSpacingItemDecoration(11, 10, true));



        rcAdapter.setClickListener(this);

        ItemTouchHelper.Callback callback =
                new SimpleItemTouchHelperCallback(rcAdapter);
        ItemTouchHelper touchHelper = new ItemTouchHelper(callback);
        touchHelper.attachToRecyclerView(recyclerView);

        recyclerView.setAdapter(rcAdapter);



    }

    private List<ButtonItem> getHorizontalDataFromSharedPreferences(){
        Gson gson = new Gson();
        List<ButtonItem> productFromShared = new ArrayList<>();
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAGH, Context.MODE_PRIVATE);
        String jsonPreferences = sharedPref.getString(PRODUCT_TAGH, "");
        Log.d("GETSharedPreferences", jsonPreferences);
        Type type = new TypeToken<List<ButtonItem>>() {}.getType();
        productFromShared = gson.fromJson(jsonPreferences, type);



        return productFromShared;
    }

    private void setHorizontalDataFromSharedPreferences(List<ButtonItem> curProduct){
        Gson gson = new Gson();
        String jsonCurProduct = gson.toJson(curProduct);
        Log.d("SharedPreferences", jsonCurProduct);
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAGH, Context.MODE_PRIVATE);
        sharedPref.edit().remove(PREFS_TAGH).commit();
        SharedPreferences.Editor editor = sharedPref.edit();

        editor.putString(PRODUCT_TAGH, jsonCurProduct);
        editor.commit();
    }

    @Override
    public void onClick(View view, int position) {

        List<ButtonItem> buttons = rcAdapter.getItems();
        Toast.makeText(EditTecladoHorizontalActivity.this, buttons.get(position).getButtonValue(),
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
