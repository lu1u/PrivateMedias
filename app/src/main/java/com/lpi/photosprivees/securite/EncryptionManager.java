package com.lpi.photosprivees.securite;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.lpi.photosprivees.BuildConfig;
import com.lpi.photosprivees.R;
import com.lpi.photosprivees.externalstorage.ExternalStorage;
import com.lpi.photosprivees.fichiers.Fichier;
import com.lpi.photosprivees.fichiers.FichierCrypte;
import com.lpi.photosprivees.fichiers.FichierExterne;
import com.lpi.photosprivees.media.MediaPrive;
import com.lpi.photosprivees.media.MediaPublique;
import com.lpi.photosprivees.media.PublicPrive;
import com.lpi.photosprivees.utils.BackgroundTaskWithProgress;
import com.lpi.photosprivees.utils.FileUtils;

import java.security.Provider;
import java.util.Objects;

import javax.crypto.spec.SecretKeySpec;

public class EncryptionManager
{
	private static String CLEF = BuildConfig.CLEF;
	private final SecretKeySpec _secretKey;
	private static EncryptionManager _INSTANCE;

	synchronized public static EncryptionManager getInstance()
	{
		if ( _INSTANCE == null)
			try
			{
				_INSTANCE = new EncryptionManager();
			} catch (Exception e)
			{
				e.printStackTrace();
			}
		return _INSTANCE;
	}

	private EncryptionManager() throws Exception
	{
		_secretKey = new SecretKeySpec(CLEF.getBytes(), "AES");
	}

	public FichierCrypte creerFichier(String s) throws Exception
	{
		FichierCrypte fc = new FichierCrypte();
		fc.create(s, _secretKey);
		return fc;
	}

	public FichierCrypte getFichier(@NonNull final String s) throws Exception
	{
		FichierCrypte fc = new FichierCrypte();
		fc.open( s, Fichier.MODE.MODE_READ, _secretKey);
		return fc;
	}
	private static final class CryptoProvider extends Provider
	{
		/**
		 * Creates a Provider and puts parameters
		 */
		public CryptoProvider()
		{
			super("Crypto", 1.0, "HARMONY (SHA1 digest; SecureRandom; SHA1withDSA signature)");
			put("SecureRandom.SHA1PRNG","org.apache.harmony.security.provider.crypto.SHA1PRNG_SecureRandomImpl");
			put("SecureRandom.SHA1PRNG ImplementedIn", "Software");
		}
	}

	public interface Listener
	{
		void onOK();
		void onError( @Nullable final Exception e);
	}

	public void decrypte(@NonNull final Activity activity, @NonNull final String pathInput, @NonNull final String pathOutput,
						 @NonNull final Listener listener)
	{
		BackgroundTaskWithProgress.execute(activity, R.layout.working_spinner, new BackgroundTaskWithProgress.Listener()
		{
			@Override
			public Object execute()
			{
				try
				{

					FichierCrypte input = ExternalStorage.getInstance().getFichierCrypte(FileUtils.changeExtension(pathInput, PublicPrive.EXTENSION_FICHIER_CHIFFRE));
					FichierExterne output = new FichierExterne();
					output.create(pathOutput);

					output.write(input.getInputStream());
				} catch (Exception ex)
				{
				return ex;
				}

				return null;
			}

			@Override
			public void onFinished(Object result)
			{
			if ( result == null)
				listener.onOK();
			else
			{
				if( result instanceof Exception)
					listener.onError((Exception) result);
				else
					listener.onError(null);
			}
			}
		});
	}
}
