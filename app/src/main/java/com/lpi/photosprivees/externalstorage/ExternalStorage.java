package com.lpi.photosprivees.externalstorage;


import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import com.lpi.photosprivees.fichiers.Fichier;
import com.lpi.photosprivees.fichiers.FichierCrypte;
import com.lpi.photosprivees.fichiers.FichierExterne;
import com.lpi.photosprivees.securite.EncryptionManager;

import java.io.File;

public class ExternalStorage
{
	private File _repertoireRacine;
	static ExternalStorage _INSTANCE;
	private final static String TAG = "Externalstorage";

	public static ExternalStorage getInstance()
	{
		if (_INSTANCE == null)
			_INSTANCE = new ExternalStorage();

		return _INSTANCE;
	}

	/***
	 * Creer un repertoire de stockage dans le repertoire Documents de la carte d'extension
	 */
	private ExternalStorage()
	{
	}

	public void init(@Nullable final String repertoire)
	{
		File racine = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
		_repertoireRacine = new File(racine.getAbsoluteFile() + File.separator + repertoire);

		if (!_repertoireRacine.exists())
		{
			if (!_repertoireRacine.mkdirs())
			{
				Log.e(TAG, "Problem creating Image folder");
			}
		}
	}


	/***
	 * Calcule le chemin d'un fichier dans le stockage externe:
	 * {stockage externe}/chemin/fichier.extension devient:
	 * {repertoire racine}/chemin/fichier.extension
	 * @param file
	 * @return
	 */
	public String getExternalFilePath(@NonNull final String file)
	{
		final String sdcard = Environment.getExternalStorageDirectory().getAbsolutePath();

		String result = file;
		if ( file.startsWith(sdcard))
		    result = result.replace(sdcard, _repertoireRacine.getAbsolutePath());
		else
			result =  _repertoireRacine.getAbsolutePath() + File.separator + file;

		return result;
	}

	public FichierCrypte creerFichierPrive(@NonNull final String file)
	{
		if (_repertoireRacine == null)
			return null;

		try
		{
			EncryptionManager encryptionManager = EncryptionManager.getInstance();
			String path = getExternalFilePath( file);
			File f = new File(path);
			File parent = f.getParentFile();
			if ( ! parent.isDirectory())
				parent.mkdirs();
			return encryptionManager.creerFichier(getExternalFilePath( file));
		} catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}

	public FichierExterne getFichier(@NonNull final String file)
	{
		if (_repertoireRacine == null)
			return null;

		try
		{
			String path = getExternalFilePath( file);
			FichierExterne fe = new FichierExterne();
			fe.open(path, Fichier.MODE.MODE_READ);
			return fe;
		} catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}

	public FichierCrypte getFichierCrypte(@NonNull final String file)
	{
		if (_repertoireRacine == null)
			return null;

		try
		{
			return EncryptionManager.getInstance().getFichier(getExternalFilePath( file));

		} catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}


	/***
	 * Retourne TRUE si le fichier existe dans le repertoire de stockage
	 * @param fichier
	 * @return
	 */
	public boolean fileExist(@NonNull final String fichier)
	{
		return new File(getExternalFilePath( fichier)).exists();
	}

	public @Nullable FichierExterne createFile(@NonNull final String nomFichier)
	{
		if (_repertoireRacine == null)
		{
			Log.e(TAG, "ExternalStorage.createFile: repertoire non initialise");
			return null;
		}

		try
		{
			FichierExterne fe = new FichierExterne();
			fe.create( _repertoireRacine + File.separator + nomFichier);
			return fe;
		} catch (Exception e)
		{
			Log.e(TAG, "ExternalStorage.createFile " + nomFichier);
			Log.e(TAG, e.getLocalizedMessage());
			return null;
		}
	}

	public static File commonDocumentDirPath(@NonNull final String FolderName)
	{
		File dir = null;
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
		{
			dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS) + File.separator + FolderName);
		}
		else
		{
			dir = new File(Environment.getExternalStorageDirectory() + File.separator + FolderName);
		}

		// Make sure the path directory exists.
		if (!dir.exists())
		{
			// Make it, if it doesn't exit
			boolean success = dir.mkdirs();
			if (!success)
			{
				dir = null;
			}
		}
		return dir;
	}

	/***
	 * Creer un repertoireJe
	 * @param pathOnSD
	 * @return
	 */
	public static boolean createDirectory(@NonNull final String pathOnSD)
	{
		boolean ret = true;

		try
		{
			String externalDir = Environment.getStorageDirectory().getAbsolutePath();
			File file = new File(Environment.getExternalStorageDirectory(), pathOnSD);
			if (!file.exists())
			{
				if (!file.mkdir())
				{
					Log.e(TAG, "Problem creating Image folder");
					ret = false;
				}
				else
					ret = true;
			}
		} catch (Exception e)
		{
			Log.e(TAG, e.getLocalizedMessage());
		}
		return ret;
	}


	private static boolean isExternalStorageReadOnly()
	{
		String extStorageState = Environment.getExternalStorageState();
		if (Environment.MEDIA_MOUNTED_READ_ONLY.equals(extStorageState))
		{
			return true;
		}
		return false;
	}

	private static boolean isExternalStorageAvailable()
	{
		String extStorageState = Environment.getExternalStorageState();
		if (Environment.MEDIA_MOUNTED.equals(extStorageState))
		{
			return true;
		}
		return false;
	}

	public static boolean isStoragePermissionGranted(@NonNull final Activity context)
	{
		if (Build.VERSION.SDK_INT >= 23)
		{
			if (context.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
					== PackageManager.PERMISSION_GRANTED)
			{
				Log.v(TAG, "Permission is granted");
				return true;
			}
			else
			{

				Log.v(TAG, "Permission is revoked");
				ActivityCompat.requestPermissions(context, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
				return false;
			}
		}
		else
		{ //permission is automatically granted on sdk<23 upon installation
			Log.v(TAG, "Permission is granted");
			return true;
		}
	}


	public File getDirectory()
	{
		return _repertoireRacine;
	}

}