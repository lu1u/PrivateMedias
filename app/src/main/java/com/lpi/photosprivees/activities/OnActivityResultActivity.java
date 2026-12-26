package com.lpi.photosprivees.activities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.storage.StorageManager;
import android.provider.DocumentsContract;
import android.util.Log;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;

/***
 * Classe Activity de base pour gerer facilement les onActivityResult
 */
public abstract class OnActivityResultActivity extends AppCompatActivity
{
	private ActivityResultLauncher<Intent> _activityResultLauncher;

	private static final int REQUEST_CODE = 81223000;
	private static final int REQUEST_CODE_PICKIMAGE = 81223001;
	//private Uri baseDocumentTreeUri;

	public interface Listener
	{
		void onOK(@NonNull final Intent data);

		void onCancel();
	}
	private Listener _listener;
	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		_activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
				new ActivityResultCallback<ActivityResult>()
				{
					@Override public void onActivityResult(ActivityResult result)
					{
						Intent data = result.getData();
						if (_listener != null)
						{
							if (result.getResultCode() == Activity.RESULT_OK)
								_listener.onOK(data);
							else
								_listener.onCancel();
							_listener = null;
						}
					}
				}
		);

	}

	/***
	 * lancer une action Android qui necessite une Activity externe et dont le resultat sera reçu
	 * par onActivityResult (asynchrone)
	 * @param requestCode
	 * @param listener
	 */
	public boolean launchActivityForResult(int requestCode,@NonNull final Intent intent, @NonNull final Listener listener)
	{
		if (_listener!=null)
		{
			// Une action est deja en cours
			return false;
		}
		_listener =  listener;
		//startActivityForResult(intent, requestCode);
		_activityResultLauncher.launch(intent);
		return true;
	}


//	private Listener _listener;
//
//	public void selectFile(@NonNull final Listener listener, @NonNull final String mimeType)
//	{
//		_listener = listener;
//		Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
//		intent.addCategory(Intent.CATEGORY_OPENABLE);
//		intent.setType(mimeType);
//
//		// Optionally, specify a URI for the file that should appear in the
//		// system file picker when it loads.
//		//intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, pickerInitialUri);
//
//		startActivityForResult(intent, REQUEST_CODE_PICKIMAGE);
//	}

//	/***
//	 * Lance l'interface utilisateur Android pour creer un repertoire
//	 * @param path Repertoire initial
//	 * @param listener
//	 */
//	public void createFolderOnSD(@NonNull final String path, @NonNull final Listener listener)
//	{
//		_listener = listener;
//		if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q)
//		{
//
//			StorageManager sm = (StorageManager) getSystemService(Context.STORAGE_SERVICE);
//
//			Intent intent = sm.getPrimaryStorageVolume().createOpenDocumentTreeIntent();
//			Uri uri = intent.getParcelableExtra(DocumentsContract.EXTRA_INITIAL_URI);
//
//			String scheme = uri.toString();
//			String last = uri.getLastPathSegment();
//
//			scheme = scheme.replace(last, path);
//
//			uri = Uri.parse(scheme);
//
//			intent.putExtra("android.provider.extra.INITIAL_URI", uri);
//
//			startActivityForResult(intent, REQUEST_CODE);
//		}
//	}


//	/***
//	 * Resultat d'une action asynchrone initiee par launchActivityForResult
//	 * @param requestCode The integer request code originally supplied to
//	 *                    startActivityForResult(), allowing you to identify who this
//	 *                    result came from.
//	 * @param resultCode The integer result code returned by the child activity
//	 *                   through its setResult().
//	 * @param data An Intent, which can return result data to the caller
//	 *               (various data can be attached to Intent "extras").
//	 *
//	 */
//	@Override
//	protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data)
//	{
//		super.onActivityResult(requestCode, resultCode, data);
//
//		// Retrouver le listener associé à cette action
//		if (_listener != null)
//		{
//			if (resultCode == Activity.RESULT_OK)
//				_listener.onOK(data);
//			else
//				_listener.onCancel();
//			_listener = null;
//		}
//
////		switch (requestCode)
////		{
////			case REQUEST_CODE:
////			{
////				if (resultCode == Activity.RESULT_OK)
////				{
////
////					if (_listener != null)
////						_listener.onOK(data.getData());
////				}
////				else
////				{
////					Log.e("FileUtility", "Some Error Occurred : " + resultCode);
////					if (_listener != null)
////						_listener.onCancel();
////				}
////				break;
////			}
////
////			case REQUEST_CODE_PICKIMAGE:
////			{
////				if (resultCode == Activity.RESULT_OK)
////				{
////
////					if (_listener != null)
////						_listener.onOK(data.getData());
////				}
////				else
////				{
////					Log.e("FileUtility", "Some Error Occurred : " + resultCode);
////					if (_listener != null)
////						_listener.onCancel();
////				}
////				break;
////			}
////		}
//	}
}