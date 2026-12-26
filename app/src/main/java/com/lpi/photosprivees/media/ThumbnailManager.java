package com.lpi.photosprivees.media;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.media.ThumbnailUtils;
import android.util.Size;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.lpi.photosprivees.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/***
 * gestion des thumbnails des medias
 * Classe SINGLETON (une et une seule instance)
 */
public class ThumbnailManager
{
	public static final Bitmap.CompressFormat THUMBNAIL_COMPRESS_FORMAT = Bitmap.CompressFormat.PNG;
	public static final String THUMBNAIL_EXTENSION = ".png";
	private static ThumbnailManager _INSTANCE;
	private static Bitmap _thumbnailUnknown;
	protected final static Size SIZE = new Size(320, 320);
	private static File _directory;
	private Context _context;

	/***
	 * Retourne l'instance du singleton ThumbnailManager
	 * @return
	 */
	public static synchronized ThumbnailManager getInstance(@Nullable final Context context)
	{
		if (_INSTANCE == null)
		{
			Drawable myIcon = context.getResources().getDrawable(R.drawable.ic_launcher_foreground);
			_thumbnailUnknown = drawableToBitmap(myIcon);
			_directory = new File(context.getCacheDir().getAbsolutePath() + File.separator + "thumbnails");
			_directory.mkdirs();
			_INSTANCE = new ThumbnailManager(context);
		}

		return _INSTANCE;
	}

	private ThumbnailManager(@Nullable final Context context)
	{
		_context = context;
	}

	/***
	 * Transforme un drawable en bitmap
	 * @param drawable
	 * @return
	 */
	public static Bitmap drawableToBitmap(Drawable drawable)
	{
		Bitmap bitmap;

		if (drawable instanceof BitmapDrawable)
		{
			BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
			if (bitmapDrawable.getBitmap() != null)
			{
				return bitmapDrawable.getBitmap();
			}
		}

		if (drawable.getIntrinsicWidth() <= 0 || drawable.getIntrinsicHeight() <= 0)
			bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888); // Single color bitmap will be created of 1x1 pixel
		else
			bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);

		Canvas canvas = new Canvas(bitmap);
		drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
		drawable.draw(canvas);
		return bitmap;
	}

	/***
	 * Retourne une image representant la thumbnail pour un media
	 * @param media
	 * @return
	 */
	public @NonNull Bitmap getThumbnail(@NonNull final Media media)
	{
		Bitmap cached = getThumbnailFromCache(media);
		if (cached != null)
			return cached;

		cached = media.getThumbnail(_context);

		if (cached != null)
			enregistreThumbnailDansLeCache(media, cached);
		else
			cached = _thumbnailUnknown;

		return cached;
	}



	/***
	 * Essaie de retrouver la thumbnail d'un media dans le cache pour eviter de la recalculer
	 * @param media
	 * @return
	 */
	private @Nullable Bitmap getThumbnailFromCache(@NonNull final Media media)
	{
		File file = new File(getPathThumbnail(media));
		try
		{
			if (file.exists())
			{
				return BitmapFactory.decodeFile(file.getAbsolutePath());
			}

		} catch (Exception e)
		{
			e.printStackTrace();
		}

		return null;
	}

	static private String getPathThumbnail(Media media)
	{
		return _directory.getAbsoluteFile() + File.separator + media.getNom() + THUMBNAIL_EXTENSION;
	}

	/***
	 * Enregistre la thumbnail d'un media dans le cache
	 * @param media
	 * @param thumbnail
	 */
	public void enregistreThumbnailDansLeCache(@NonNull final Media media, @NonNull final Bitmap thumbnail)
	{
		File file = new File(getPathThumbnail(media));
		try
		{
			FileOutputStream fOut = new FileOutputStream(file);
			thumbnail.compress(THUMBNAIL_COMPRESS_FORMAT, 85, fOut);
			fOut.flush();
			fOut.close();
		} catch (IOException e)
		{
			file.delete();
		}
	}


}
