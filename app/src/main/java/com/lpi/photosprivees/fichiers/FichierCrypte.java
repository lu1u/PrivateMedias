package com.lpi.photosprivees.fichiers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class FichierCrypte  extends FichierExterne
{
	private SecretKeySpec _skeySpec;
//	//private OutputStream _outputStream;
	private Cipher _cipher;

	// Creation de fichier
	public void create(@NonNull final String path, @NonNull SecretKeySpec key) throws Exception
	{
		super.create(path);
		_skeySpec = key;
		_cipher = Cipher.getInstance("AES");
	}

	// Ouverture du fichier
	public void open(@NonNull final String path, MODE mode, @NonNull SecretKeySpec key) throws Exception
	{
		super.open(path, mode);
		_skeySpec = key;
		_cipher = Cipher.getInstance("AES");
	}
//
//	/***
//	 * Ecrire des octets dans le fichier
//	 * @param data
//	 * @throws Exception
//	 */
//	public void write(@NonNull final byte[] data) throws Exception
//	{
//		if (_mode != MODE.MODE_WRITE)
//			throw new IOException("Le fichier " + _file.getAbsolutePath() + " n'est pas ouvert en mode ecriture");
//		if (_outputStream == null)
//			throw new IOException("Fichier " + _file.getAbsolutePath() + " outputstream non initialise");
//
//		if ( _outputStream!=null)
//		{
//			_cipher.init(Cipher.ENCRYPT_MODE, _skeySpec);
//			byte[] encrypted = _cipher.doFinal(data);
//			_outputStream.write(encrypted)  ;
//		}
//	}
//
//	/***
//	 * Lit entierement le fichier et le retourne dans un tableau d'octets
//	 * @return
//	 * @throws Exception
//	 */
//	public byte[] read() throws Exception
//	{
//		if (_mode != MODE.MODE_READ)
//			throw new IOException("Le fichier " + _file.getAbsolutePath() + " n'est pas ouvert en mode lecture");
//		if (_inputStream == null)
//			throw new IOException("Fichier " + _file.getAbsolutePath() + " inputstream non initialise");
//
//		byte[] fileData = readToByteArray(_inputStream);
//		_cipher.init(Cipher.DECRYPT_MODE, _skeySpec);
//		byte[] decrypted = _cipher.doFinal(fileData);
//		return decrypted;
//	}
//
//	public @Nullable OutputStream getOutputStream()
//	{
//		return null;
//	}
//
//	public @Nullable InputStream getInputStream() throws Exception
//	{
//		if (_mode != MODE.MODE_READ)
//			throw new IOException("Le fichier " + _file.getAbsolutePath() + " n'est pas ouvert en mode lecture");
//		if (_inputStream == null)
//			throw new IOException("Fichier " + _file.getAbsolutePath() + " inputstream non initialise");
//
//		return new ByteArrayInputStream(read());
//	}
}
