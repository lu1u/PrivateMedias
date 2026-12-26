package com.lpi.photosprivees.media;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ThumbnailUtils;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.lpi.photosprivees.R;
import com.lpi.photosprivees.externalstorage.ExternalStorage;
import com.lpi.photosprivees.fichiers.FichierExterne;
import com.lpi.photosprivees.options.OptionsAffichage;
import com.lpi.photosprivees.utils.FileUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class MediaPrive extends Media
{
	private String _fichierInformation;
	private final static String TAG = "MediaPrive";

	/***
	 * Lit un media privé
	 * Les infos sont contenues dans un fichier .txt avec le meme nom que le media
	 */
	public MediaPrive( @NonNull final String f)
	{
		// Lire les infos du media a partir du fichier
		try
		{
			_fichierInformation = f;
			InputStream in = new FileInputStream(f);
			BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;

			while ((line = br.readLine()) != null)
			{
				String[] tokens = line.split(SEPARATEUR_VALEURS);
				if (tokens.length > 1)
					_attributs.put(tokens[0], tokens[1]);
			}
			br.close();
			in.close();
		} catch (Exception e)
		{
			Log.e(TAG, e.getMessage());
		}
	}



	/***
	 * Retrouve la thumbnail d'une photo
	 */
	@Override
	protected void getThumbnailPhoto()
	{
		if (_thumbnail!=null)
			return;
		// Tenter a partir du nom de fichier
		try
		{
			FichierExterne fi = ExternalStorage.getInstance().getFichier(getMediaPath());
			byte[] bytes = fi.read();
			Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
			//Bitmap bitmap = BitmapFactory.decodeFile(getMediaPath());
			_thumbnail = ThumbnailUtils.extractThumbnail(bitmap, SIZE.getWidth(), SIZE.getHeight());
			//_thumbnail = ThumbnailUtils.createImageThumbnail(new File(getMediaPath()), SIZE, null);
		} catch (Exception ex)
		{
			_thumbnail = null;
			Log.e(TAG, ex.getLocalizedMessage());
			Log.e(TAG, "Media path: " + getMediaPath());
			//	Log.e(TAG, "Uri: " + contentUri.getPath());
		}
	}

	/***
	 * Retrouve la thumbnail d'une video
	 */
	@Override
	@SuppressLint("NewApi")
	protected void getThumbnailVideo()
	{
		if (_thumbnail!=null)
			return;
		// TODO: extraire la thumbnail d'une video chiffree: peut être l'extraire AVANT de la chiffrer
		super.getThumbnailVideo();
	}

	/***
	 * Ajoute les medias privés qui sont stockés dans le repertoire des medias prives
	 */
	public static void ajouteMedias(@Nullable final Activity context,   @NonNull ArrayList<ListeItem> medias, int optionType)
	{
		try
		{
			File directory = ExternalStorage.getInstance().getDirectory(); //new File(PublicPrive.getInstance(context).getRepertoireStockagePrive());
			File[] fichiers = directory.listFiles(file ->
			{
				String extension = "." + FileUtils.getExtension(file.getName());
				return PublicPrive.EXTENSION_FICHIER_INFOS.equals( extension );
			});

			if (fichiers != null)
			{
				final boolean inclurePhotos = (optionType & OptionsAffichage.OPTION_TYPES_IMAGES) != 0;
				final boolean inclureVideos = (optionType & OptionsAffichage.OPTION_TYPES_VIDEOS) != 0;

				for (File f : fichiers)
				{
					//if (extensionOk(f))
					{
						MediaPrive media = new MediaPrive(f.getAbsolutePath());
						boolean inclure = false;
						if (media.isPhoto())
							inclure = inclurePhotos;
						else if (media.isVideo())
							inclure = inclureVideos;
						if (inclure)
							medias.add(media);
					}
				}
			}
		} catch (Exception e)
		{
			Log.e(TAG, e.getMessage());
		}
	}


	/***
	 * Retourne le chemin contenant le media
	 */
	@NonNull
	@Override
	public String getMediaPath()
	{
		return getAttributString(Media.KEY_URI_MEDIA);
	}

	@Override
	public void remplitListeItem(Context context , @NonNull MediasRecyclerViewAdapter.MyViewHolder h)
	{
		if ( h instanceof  MediasRecyclerViewAdapter.ViewHolderMedia)
		{
			MediasRecyclerViewAdapter.ViewHolderMedia holder = (MediasRecyclerViewAdapter.ViewHolderMedia) h;
			setThumbnail(context, holder.imThumbnail);
			holder.imPrivee.setImageResource(R.drawable.hide);

			if (isPhoto())
			{
				holder.imType.setImageResource(R.drawable.image);
				holder.tvLongueur.setVisibility(View.GONE);
			}
			else if (isVideo())
			{
				holder.imType.setImageResource(R.drawable.video);
				setLongueurVideo(context, holder.tvLongueur);
			}
		}
	}

	@Override
	public boolean isPrive()
	{
		return true;
	}


	/***
	 *
	 */
	public String getFichierInformation()
	{
		return _fichierInformation;
	}

}
