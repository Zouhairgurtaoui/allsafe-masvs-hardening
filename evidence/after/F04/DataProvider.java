package infosecadventures.allsafe.challenges;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class DataProvider extends ContentProvider {

    private static final String AUTHORITY =
            "infosecadventures.allsafe.dataprovider";

    private static final String PATH_NOTE = "note";

    private static final int NOTES = 123;

    private static final String TABLE_NOTE = "note";

    private static final String[] ALLOWED_COLUMNS = {
            "id",
            "user",
            "note"
    };

    private static final UriMatcher URI_MATCHER =
            new UriMatcher(UriMatcher.NO_MATCH);

    static {
        URI_MATCHER.addURI(AUTHORITY, PATH_NOTE, NOTES);
    }

    private NoteDatabaseHelper noteDatabaseHelper;

    @Override
    public boolean onCreate() {
        if (getContext() == null) {
            return false;
        }

        noteDatabaseHelper = new NoteDatabaseHelper(getContext());
        return true;
    }

    private void validateUri(Uri uri) {
        if (uri == null || URI_MATCHER.match(uri) != NOTES) {
            throw new IllegalArgumentException("Unsupported URI");
        }
    }

    private void validateColumns(ContentValues values) {
        if (values == null || values.size() == 0) {
            throw new IllegalArgumentException("Empty values are not allowed");
        }

        for (String column : values.keySet()) {
            boolean allowed = false;

            for (String allowedColumn : ALLOWED_COLUMNS) {
                if (allowedColumn.equals(column)) {
                    allowed = true;
                    break;
                }
            }

            if (!allowed) {
                throw new IllegalArgumentException("Invalid column: " + column);
            }
        }
    }

    private void validateProjection(String[] projection) {
        if (projection == null) {
            return;
        }

        for (String column : projection) {
            boolean allowed = false;

            for (String allowedColumn : ALLOWED_COLUMNS) {
                if (allowedColumn.equals(column)) {
                    allowed = true;
                    break;
                }
            }

            if (!allowed) {
                throw new IllegalArgumentException("Invalid projection column");
            }
        }
    }

    @Nullable
    @Override
    public Cursor query(
            @NonNull Uri uri,
            @Nullable String[] projection,
            @Nullable String selection,
            @Nullable String[] selectionArgs,
            @Nullable String sortOrder) {

        validateUri(uri);
        validateProjection(projection);

        SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
        queryBuilder.setTables(TABLE_NOTE);

        Cursor cursor = queryBuilder.query(
                noteDatabaseHelper.getReadableDatabase(),
                projection,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder
        );

        if (cursor != null && getContext() != null) {
            cursor.setNotificationUri(
                    getContext().getContentResolver(),
                    uri
            );
        }

        return cursor;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        validateUri(uri);
        return "vnd.android.cursor.dir/vnd.infosecadventures.note";
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        validateUri(uri);
        validateColumns(values);

        SQLiteDatabase database = noteDatabaseHelper.getWritableDatabase();

        long id = database.insertOrThrow(
                TABLE_NOTE,
                null,
                values
        );

        Uri result = ContentUris.withAppendedId(uri, id);

        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }

        return result;
    }

    @Override
    public int delete(
            @NonNull Uri uri,
            @Nullable String selection,
            @Nullable String[] selectionArgs) {

        validateUri(uri);

        int rowsDeleted = noteDatabaseHelper.getWritableDatabase().delete(
                TABLE_NOTE,
                selection,
                selectionArgs
        );

        if (rowsDeleted > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }

        return rowsDeleted;
    }

    @Override
    public int update(
            @NonNull Uri uri,
            @Nullable ContentValues values,
            @Nullable String selection,
            @Nullable String[] selectionArgs) {

        validateUri(uri);
        validateColumns(values);

        int rowsUpdated = noteDatabaseHelper.getWritableDatabase().update(
                TABLE_NOTE,
                values,
                selection,
                selectionArgs
        );

        if (rowsUpdated > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }

        return rowsUpdated;
    }
}