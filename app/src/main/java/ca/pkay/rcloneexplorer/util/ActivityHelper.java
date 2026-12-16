package ca.pkay.rcloneexplorer.util;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import ca.pkay.rcloneexplorer.R;
import es.dmoral.toasty.Toasty;

public class ActivityHelper {

    private static final String TAG = "ActivityHelper";

    public static final int FOLLOW_SYSTEM = 0;
    public static final int DARK = 1;
    public static final int LIGHT = 2;



    @SuppressLint("CheckResult")
    public static void tryStartActivity(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            showErrorToast(context, intent);
        }
    }

    @SuppressLint("CheckResult")
    public static void tryStartActivityForResult(Fragment fragment, Intent intent, int requestCode) {
        try {
            if (!fragment.isAdded()) {
                FLog.w(TAG, "tryStartActivityForResult: fragment is not attached, can't start");
                return;
            }
            fragment.startActivityForResult(intent, requestCode);
        } catch (ActivityNotFoundException e) {
            showErrorToast(fragment.getContext(), intent);
        }
    }

    public static void tryStartActivityForResult(Activity activity, Intent intent, int requestCode) {
        try {
            activity.startActivityForResult(intent, requestCode);
        } catch (ActivityNotFoundException e) {
            showErrorToast(activity, intent);
        }
    }

    private static boolean requiresDocumentsUI(Intent intent) {
        if (null == intent || null == intent.getAction()) {
            return false;
        }
        switch (intent.getAction()) {
            case Intent.ACTION_GET_CONTENT:
            case Intent.ACTION_CREATE_DOCUMENT:
            case Intent.ACTION_OPEN_DOCUMENT:
            case Intent.ACTION_OPEN_DOCUMENT_TREE:
                return true;
            default:
                return false;
        }
    }

    private static void showErrorToast(final Context context, Intent intent) {
        Looper main = Looper.getMainLooper();
        String errorMessage = requiresDocumentsUI(intent) ?
                context.getString(R.string.documentsui_missing) :
                context.getString(R.string.no_app_found_for_this_link);
        Toast errorToast = Toasty.error(context, errorMessage, Toast.LENGTH_LONG, true);
        if (main.equals(Looper.myLooper())) {
            errorToast.show();
        } else {
            new Handler(main).post(errorToast::show);
        }
    }

    public static void tryStartService(@NonNull Context context, @NonNull Intent intent) {
        try {
            context.startService(intent);
        } catch (IllegalStateException e) {
            FLog.e(TAG, "Host context state is invalid, not starting service", e);
        }
    }

    public static void applyTheme(Activity activity) {
        applyDarkMode(activity);installFocusHighlight(activity); quitarFocoSobrante(activity); irAlBotonFlotante(activity); volverDesdeBotonFlotante(activity);
    }

    public static boolean isDarkTheme(Context context) {
        String mode = PreferenceManager.getDefaultSharedPreferences(context).getString(context.getString(R.string.pref_key_theme), String.valueOf(FOLLOW_SYSTEM));

        if(mode.equals(String.valueOf(LIGHT))) {
            return false;
        } else if(mode.equals(String.valueOf(DARK))) {
            return true;
        } else {
            Configuration config = context.getApplicationContext().getResources().getConfiguration();
            int currentNightMode = config.uiMode & Configuration.UI_MODE_NIGHT_MASK;
            switch (currentNightMode) {
                case Configuration.UI_MODE_NIGHT_NO:
                    return false;
                case Configuration.UI_MODE_NIGHT_YES:
                    return true;
            }
        }
        return false;
    }

    public static void applyDarkMode(Activity activity) {
        String mode = PreferenceManager.getDefaultSharedPreferences(activity).getString(activity.getString(R.string.pref_key_theme), String.valueOf(FOLLOW_SYSTEM));

        if(mode.equals(String.valueOf(LIGHT))) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else if(mode.equals(String.valueOf(DARK))) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
    }    private static void installFocusHighlight(final Activity activity) {
        if (android.os.Build.VERSION.SDK_INT < 23) {
            return;
        }
        android.view.ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
        observer.addOnGlobalFocusChangeListener(new android.view.ViewTreeObserver.OnGlobalFocusChangeListener() {
            private java.lang.ref.WeakReference<View> lastView;
            private android.graphics.drawable.Drawable lastForeground;

            @Override
            public void onGlobalFocusChanged(View oldFocus, View newFocus) {
                if (newFocus != null && newFocus.getId() == R.id.file_explorer_list
                        && newFocus instanceof android.view.ViewGroup) {
                    final android.view.ViewGroup list = (android.view.ViewGroup) newFocus;
                    list.post(new Runnable() {
                        @Override
                        public void run() {
                            list.setFocusable(false);
                            View first = list.getChildAt(0);
                            if (first != null) {
                                first.requestFocus();
                            }
                        }
                    });
            }
                                if (newFocus != null && newFocus.getId() == R.id.background) {
                    final View raiz = newFocus;
                    raiz.post(new Runnable() {
                        @Override
                        public void run() {
                            raiz.setFocusable(false);
                            raiz.setFocusableInTouchMode(false);
                            View lista = activity.findViewById(R.id.file_explorer_list);
                            if (lista instanceof android.view.ViewGroup) {
                                View primera = ((android.view.ViewGroup) lista).getChildAt(0);
                                if (primera != null) {
                                    primera.requestFocus();
                                }
                            }
                        }
                    });
                                }
                                try {
                    String vista = "sin foco";
                    if (newFocus != null) {
                        vista = newFocus.getClass().getSimpleName() + " (" + (newFocus.getId() == View.NO_ID ? "sin id" : activity.getResources().getResourceEntryName(newFocus.getId())) + ")";
                        if (newFocus.getParent() != null) {
                            vista = vista + " dentro de " + newFocus.getParent().getClass().getSimpleName();
                        }
                    }
                    //android.widget.Toast.makeText(activity, vista, android.widget.Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {
                                }
                View previous = lastView != null ? lastView.get() : null;
                if (previous != null) {
                    previous.setForeground(lastForeground);
                }
                lastView = null;
                lastForeground = null;
                                if (newFocus instanceof com.google.android.material.floatingactionbutton.FloatingActionButton
                        && oldFocus != null
                        && !(oldFocus instanceof com.google.android.material.floatingactionbutton.FloatingActionButton)) {
                    ultimaVistaAntesDelBoton = new java.lang.ref.WeakReference<>(oldFocus);
                                }
                                if (newFocus != null && newFocus.getParent() instanceof androidx.recyclerview.widget.RecyclerView) {
                    newFocus.setOnKeyListener(TECLAS_LISTA);
                                }
                if (newFocus == null) {
                    return;
                }
                float density = activity.getResources().getDisplayMetrics().density;
                android.graphics.drawable.GradientDrawable border = new android.graphics.drawable.GradientDrawable();
                border.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
                border.setColor(0x33FFFFFF);
                border.setStroke(Math.round(3 * density), 0xFFFFFFFF);
                border.setCornerRadius(12 * density);
                lastForeground = newFocus.getForeground();
                lastView = new java.lang.ref.WeakReference<>(newFocus);
                newFocus.setForeground(border);
            }
        });
    }
        private static void quitarFocoSobrante(final Activity activity) {
        final View raiz = activity.getWindow().getDecorView();
        raiz.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                recorrerYQuitarFoco(raiz);
            }
        });
    }

    private static void recorrerYQuitarFoco(View vista) {
                if (vista instanceof androidx.recyclerview.widget.RecyclerView) {
            androidx.recyclerview.widget.RecyclerView lista = (androidx.recyclerview.widget.RecyclerView) vista;
            if (lista.getItemAnimator() != null) {
                lista.setItemAnimator(null);
            }
                }
        int id = vista.getId();
        if (id == R.id.provider_tv || id == R.id.provider_rb || id == R.id.icons) {
            View fila = vista;
            while (fila.getParent() instanceof View
                    && !(fila.getParent() instanceof androidx.recyclerview.widget.RecyclerView)) {
                fila = (View) fila.getParent();
            }
            if (fila != vista && fila.getParent() instanceof androidx.recyclerview.widget.RecyclerView
                    && (fila.isFocusable() || fila.isClickable())) {
                if (!fila.isFocusable()) {
                    fila.setFocusable(true);
                }
                if (vista.isFocusable()) {
                    vista.setFocusable(false);
                    vista.setFocusableInTouchMode(false);
                }
            }
        } else if (id == R.id.breadcrumb_view) {
            if (vista.isFocusable()) {
                vista.setFocusable(false);
                vista.setFocusableInTouchMode(false);
            }
        }
        if (vista instanceof android.view.ViewGroup) {
            android.view.ViewGroup grupo = (android.view.ViewGroup) vista;
            for (int i = 0; i < grupo.getChildCount(); i++) {
                recorrerYQuitarFoco(grupo.getChildAt(i));
            }
        }
    }
        private static final View.OnKeyListener TECLAS_LISTA = new View.OnKeyListener() {
        @Override
        public boolean onKey(View fila, int keyCode, android.view.KeyEvent evento) {
                        if (keyCode == android.view.KeyEvent.KEYCODE_DPAD_RIGHT) {
                View botonSiguiente = fila.getRootView().findViewById(R.id.next);
                if (botonSiguiente != null && botonSiguiente.getVisibility() == View.VISIBLE
                        && botonSiguiente.isFocusable()) {
                    if (evento.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                        botonSiguiente.requestFocus();
                    }
                    return true;
                }
                return false;
                        }
            if (keyCode != android.view.KeyEvent.KEYCODE_DPAD_DOWN
                    && keyCode != android.view.KeyEvent.KEYCODE_DPAD_UP) {
                return false;
            }
            if (!(fila.getParent() instanceof androidx.recyclerview.widget.RecyclerView)) {
                return false;
            }
            androidx.recyclerview.widget.RecyclerView lista = (androidx.recyclerview.widget.RecyclerView) fila.getParent();
            androidx.recyclerview.widget.RecyclerView.LayoutManager administrador = lista.getLayoutManager();
            if (!(administrador instanceof androidx.recyclerview.widget.LinearLayoutManager)
                    || ((androidx.recyclerview.widget.LinearLayoutManager) administrador).getOrientation()
                    != androidx.recyclerview.widget.RecyclerView.VERTICAL
                    || lista.getAdapter() == null) {
                return false;
            }
            int posicion = lista.getChildAdapterPosition(fila);
            if (posicion == androidx.recyclerview.widget.RecyclerView.NO_POSITION) {
                return false;
            }
            int paso = keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1;
            int destino = posicion + paso;
            if (destino < 0) {
                return false;
            }
            if (evento.getAction() != android.view.KeyEvent.ACTION_DOWN) {
                return true;
            }
            if (destino < lista.getAdapter().getItemCount()) {
                enfocarFila(lista, destino, paso);
            }
            return true;
        }
    };

    private static void enfocarFila(final androidx.recyclerview.widget.RecyclerView lista, final int posicion, final int paso) {
        androidx.recyclerview.widget.RecyclerView.ViewHolder fila = lista.findViewHolderForAdapterPosition(posicion);
        if (fila != null) {
            if (!fila.itemView.requestFocus()) {
                int siguiente = posicion + paso;
                if (siguiente >= 0 && siguiente < lista.getAdapter().getItemCount()) {
                    enfocarFila(lista, siguiente, paso);
                }
            }
            return;
        }
        lista.scrollToPosition(posicion);
        lista.post(new Runnable() {
            @Override
            public void run() {
                androidx.recyclerview.widget.RecyclerView.ViewHolder nueva = lista.findViewHolderForAdapterPosition(posicion);
                if (nueva != null) {
                    nueva.itemView.requestFocus();
                }
            }
        });
    }
        private static void irAlBotonFlotante(final Activity activity) {
        final android.view.Window ventana = activity.getWindow();
        final android.view.Window.Callback original = ventana.getCallback();
        if (original == null) {
            return;
        }
        ventana.setCallback(new androidx.appcompat.view.WindowCallbackWrapper(original) {
            @Override
            public boolean dispatchKeyEvent(android.view.KeyEvent evento) {
                if (evento.getKeyCode() == android.view.KeyEvent.KEYCODE_DPAD_RIGHT
                        && evento.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                    View actual = activity.getCurrentFocus();
                    if (actual != null && !(actual instanceof android.widget.EditText)) {
                        View raiz = actual.getRootView();
                        if (raiz instanceof android.view.ViewGroup
                                && android.view.FocusFinder.getInstance().findNextFocus(
                                (android.view.ViewGroup) raiz, actual, View.FOCUS_RIGHT) == null) {
                            View boton = buscarBotonFlotante(raiz, actual);
                            if (boton != null) {
                                boton.requestFocus();
                                return true;
                            }
                        }
                    }
                }
                return super.dispatchKeyEvent(evento);
            }
        });
    }

    private static View buscarBotonFlotante(View vista, View excluir) {
        if (vista != excluir
                && vista instanceof com.google.android.material.floatingactionbutton.FloatingActionButton
                && vista.isShown() && vista.isFocusable()) {
            return vista;
        }
        if (vista instanceof android.view.ViewGroup) {
            android.view.ViewGroup grupo = (android.view.ViewGroup) vista;
            for (int i = 0; i < grupo.getChildCount(); i++) {
                View encontrado = buscarBotonFlotante(grupo.getChildAt(i), excluir);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }
        private static java.lang.ref.WeakReference<View> ultimaVistaAntesDelBoton;

    private static void volverDesdeBotonFlotante(final Activity activity) {
        final android.view.Window ventana = activity.getWindow();
        final android.view.Window.Callback original = ventana.getCallback();
        if (original == null) {
            return;
        }
        ventana.setCallback(new androidx.appcompat.view.WindowCallbackWrapper(original) {
            @Override
            public boolean dispatchKeyEvent(android.view.KeyEvent evento) {
                if (evento.getKeyCode() == android.view.KeyEvent.KEYCODE_DPAD_LEFT
                        && evento.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                    View actual = activity.getCurrentFocus();
                    if (actual instanceof com.google.android.material.floatingactionbutton.FloatingActionButton) {
                        View destino = null;
                        if (ultimaVistaAntesDelBoton != null) {
                            View anterior = ultimaVistaAntesDelBoton.get();
                            if (anterior != null && anterior.isShown() && anterior.isFocusable()) {
                                destino = anterior;
                                View fila = anterior;
                                while (fila.getParent() instanceof View
                                        && !(fila.getParent() instanceof androidx.recyclerview.widget.RecyclerView)) {
                                    fila = (View) fila.getParent();
                                }
                                if (fila.getParent() instanceof androidx.recyclerview.widget.RecyclerView
                                        && fila.isFocusable()) {
                                    destino = fila;
                                }
                            }
                        }
                        if (destino == null) {
                            destino = buscarPrimeraFila(actual.getRootView());
                        }
                        if (destino != null) {
                            destino.requestFocus();
                            return true;
                        }
                    }
                }
                return super.dispatchKeyEvent(evento);
            }
        });
    }

    private static View buscarPrimeraFila(View vista) {
        if (vista instanceof androidx.recyclerview.widget.RecyclerView && vista.isShown()) {
            androidx.recyclerview.widget.RecyclerView lista = (androidx.recyclerview.widget.RecyclerView) vista;
            for (int i = 0; i < lista.getChildCount(); i++) {
                View fila = lista.getChildAt(i);
                if (fila.isFocusable()) {
                    return fila;
                }
            }
        }
        if (vista instanceof android.view.ViewGroup) {
            android.view.ViewGroup grupo = (android.view.ViewGroup) vista;
            for (int i = 0; i < grupo.getChildCount(); i++) {
                View encontrado = buscarPrimeraFila(grupo.getChildAt(i));
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }
}
