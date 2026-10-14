import os
import zipfile

def zipdir(path, ziph):
    for root, dirs, files in os.walk(path):
        # Exclude massive directories
        exclude_dirs = ['.venv', 'weights', '__pycache__', 'AnnotX_Studio_Pro_App', 'build', 'dist', '.git']
        for d in exclude_dirs:
            if d in dirs:
                dirs.remove(d)
                
        for file in files:
            # Skip massive files that are not code
            if file.endswith('.pt') or file.endswith('.mp4') or file.endswith('.dll') or file.endswith('.pyd'):
                continue
            file_path = os.path.join(root, file)
            arcname = os.path.relpath(file_path, os.path.dirname(path))
            ziph.write(file_path, arcname)

if __name__ == '__main__':
    zip_path = r'C:\Users\Shankar\UrbanSetu\Annotx_Micro.zip'
    folder_path = r'C:\Users\Shankar\UrbanSetu\Annotx\code'
    
    print("Creating Micro zip...")
    with zipfile.ZipFile(zip_path, 'w', zipfile.ZIP_DEFLATED) as zipf:
        zipdir(folder_path, zipf)
        
    size_mb = os.path.getsize(zip_path) / (1024 * 1024)
    print(f"Created {zip_path} (Size: {size_mb:.2f} MB)")
