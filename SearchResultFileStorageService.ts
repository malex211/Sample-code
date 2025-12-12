/**
 *  Stores the search results in Google Drive file
 */
class SearchResultFileStorageService {
    private readonly ROOT_FOLDER_NAME: string = "jofogas_script_search_results"
    private readonly folder

    constructor() {
        const folderIterator = DriveApp.getFoldersByName(this.ROOT_FOLDER_NAME)
        if (folderIterator.hasNext()) {
            this.folder = folderIterator.next()
            console.info("Found existing root folder")
        } else {
            this.folder = DriveApp.createFolder(this.ROOT_FOLDER_NAME)
            console.info("A new root folder was created")
        }
    }

    removeUnusedCacheItems(searchTermArray: string[]) {
        console.info("Removing unused cache items")

        const fileNamesToKeep = searchTermArray.map((key) =>
            this.generateFileName(key)
        )
        console.info(`File names to keep: ${fileNamesToKeep}`)

        const filesIterator = this.folder.getFiles()
        while (filesIterator.hasNext()) {
            const file = filesIterator.next()
            if (!fileNamesToKeep.includes(file.getName())) {
                this.removeFile(file)
            }
        }
    }

    getSearchResultArray(searchTerm: string) {
        const targetFileName = this.generateFileName(searchTerm)

        const fileIterator = this.folder.getFilesByName(targetFileName)

        if (!fileIterator.hasNext()) {
            return []
        }

        const jsonString = fileIterator.next().getBlob().getDataAsString()
        return JSON.parse(jsonString)
    }

    saveSearchResultArray(searchTerm: string, newSearchResultArray) {
        const jsonString = JSON.stringify(newSearchResultArray, null, 2)

        const targetFileName = this.generateFileName(searchTerm)

        this.removeFiles(this.folder.getFilesByName(targetFileName))

        this.folder.createFile(targetFileName, jsonString)

        console.info(
            `Search result with ${newSearchResultArray.length} items was saved into file: ${targetFileName}`
        )
    }

    private generateFileName(searchTerm: string): string {
        const actualSearchTerm = searchTerm.includes("|")
            ? searchTerm.split("|")[0].trim()
            : searchTerm
        return `${actualSearchTerm}.json`
    }

    private removeFiles(fileIterator): void {
        while (fileIterator.hasNext()) {
            this.removeFile(fileIterator.next())
        }
    }

    private removeFile(file): void {
        console.info(`Removing file: ${file.getName()}`)
        Drive.Files.remove(file.getId())
    }
}
