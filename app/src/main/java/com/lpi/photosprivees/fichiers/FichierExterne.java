package com.lpi.photosprivees.fichiers;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class FichierExterne extends Fichier
{
	// Creation de fichier
	public void create(@NonNull final String path) throws Exception
	{
		super.create(path);
		File f = new File(path);
		if ( f.exists())
			f.delete();
		
		f.createNewFile();
	}

	// Ouverture du fichier
	public void open( @NonNull final String path, MODE mode) throws Exception
	{
		super.open(path, mode);
//		if ( mode == MODE.MODE_WRITE)
//			_outputStream = new FileOutputStream(path);
//		else
//			if ( mode == MODE.MODE_READ)
//				_inputStream =   new FileInputStream( path );
	}

	public @Nullable OutputStream getOutputStream()
	{
		try
		{
			OutputStream os = new FileOutputStream(_file.getAbsolutePath(), false);//context.getContentResolver().openOutputStream(contentUri, "w");
			return os;
		}
		catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}

	public @Nullable InputStream getInputStream()
	{
		try
		{
			InputStream is = new FileInputStream(_file.getAbsolutePath());//context.getContentResolver().openOutputStream(contentUri, "w");
			return is;
		}
		catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
}
